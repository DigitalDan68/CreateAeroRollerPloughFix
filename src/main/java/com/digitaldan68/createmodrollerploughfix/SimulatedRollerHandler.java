package com.digitaldan68.createmodrollerploughfix;

import com.digitaldan68.createmodrollerploughfix.config.SimulatedBehaviorConfig;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementBehaviour;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Server-side equivalent of Create's roller actor for a Sable sub-level.
 * Sable retains the roller block entity, so its filter and rolling mode stay
 * editable normally; this class supplies the missing world-motion callback.
 */
public final class SimulatedRollerHandler {

    private static final double MAX_SWEEP_DISTANCE = 16;
    private static final ResourceLocation CREATIVE_ENCASED_ROLLER =
        ResourceLocation.fromNamespaceAndPath("createcasing", "creative_mechanical_roller");

    private SimulatedRollerHandler() {
    }

    public static Vec3 tick(RollerBlockEntity roller, ServerSubLevel subLevel, Vec3 previousWorldPos) {
        ServerLevel level = (ServerLevel) roller.getLevel();
        if (level == null) {
            return previousWorldPos;
        }

        BlockPos localPos = roller.getBlockPos();
        // This is the exact active-area offset used by Create's
        // RollerMovementBehaviour: forward by 0.45 blocks and down two.
        // The first version used the roller's own block position, which put
        // paving one block above Create's normal target surface.
        Vec3 worldPos = projectedActivePosition(level, localPos, roller.getBlockState());
        // Continue tracking the projected position while disabled. This makes
        // a live config change safe: enabling the feature cannot pave a path
        // the roller travelled while it was off.
        if (!SimulatedBehaviorConfig.isSimulatedRollerEnabled()
            || SimulatedRedstoneLocking.isLocked(roller)) {
            return worldPos;
        }
        if (roller.filtering == null || previousWorldPos == null) {
            return worldPos;
        }
        BlockPos previousBlock = BlockPos.containing(previousWorldPos);
        BlockPos destination = BlockPos.containing(worldPos);
        if (previousBlock.equals(destination)) {
            return worldPos;
        }

        Vec3 movement = worldPos.subtract(previousWorldPos);
        // A large pose jump can come from teleporting a contraption.
        if (movement.lengthSqr() > MAX_SWEEP_DISTANCE * MAX_SWEEP_DISTANCE) {
            return worldPos;
        }
        if (movement.dot(projectedFacing(level, localPos, roller.getBlockState())) > 0) {
            Direction up = projectedUp(level, localPos);
            // Visit each cell crossed by the active point, including intermediate
            // cells when two block boundaries are crossed in the same tick.
            // Minecraft extends the segment slightly at both ends. Ignore any
            // cell outside the range of the actual start and end positions.
            BlockGetter.traverseBlocks(previousWorldPos, worldPos, previousBlock, (start, target) -> {
                if (!target.equals(start) && withinSweepBounds(target, start, destination) && level.isLoaded(target)) {
                    roll(level, subLevel, roller, target.immutable(), up);
                }
                return target.equals(destination) ? Boolean.TRUE : null;
            }, start -> null);
        }

        return worldPos;
    }

    private static boolean withinSweepBounds(BlockPos target, BlockPos start, BlockPos end) {
        return within(target.getX(), start.getX(), end.getX())
            && within(target.getY(), start.getY(), end.getY())
            && within(target.getZ(), start.getZ(), end.getZ());
    }

    private static boolean within(int coordinate, int start, int end) {
        return coordinate >= Math.min(start, end) && coordinate <= Math.max(start, end);
    }

    private static Vec3 projectedFacing(ServerLevel level, BlockPos localPos, BlockState state) {
        Direction localFacing = state.getValue(RollerBlock.FACING);
        Vec3 center = Sable.HELPER.projectOutOfSubLevel(level, localPos.getCenter());
        Vec3 projectedFront = Sable.HELPER.projectOutOfSubLevel(level,
            localPos.getCenter().add(Vec3.atLowerCornerOf(localFacing.getNormal())));
        return projectedFront.subtract(center);
    }

    private static Vec3 projectedActivePosition(ServerLevel level, BlockPos localPos, BlockState state) {
        Direction facing = state.getValue(RollerBlock.FACING);
        Vec3 activeOffset = Vec3.atLowerCornerOf(facing.getNormal()).scale(0.45).subtract(0, 2, 0);
        return Sable.HELPER.projectOutOfSubLevel(level, localPos.getCenter().add(activeOffset));
    }

    /** Returns the contraption's local-up direction after its Sable pose is applied. */
    private static Direction projectedUp(ServerLevel level, BlockPos localPos) {
        Vec3 center = Sable.HELPER.projectOutOfSubLevel(level, localPos.getCenter());
        Vec3 projectedUp = Sable.HELPER.projectOutOfSubLevel(level, localPos.getCenter().add(0, 1, 0));
        Vec3 delta = projectedUp.subtract(center);
        return Direction.getNearest(delta.x, delta.y, delta.z);
    }

    private static void roll(ServerLevel level, ServerSubLevel subLevel, RollerBlockEntity roller, BlockPos position,
                             Direction up) {
        ItemStack filter = roller.filtering.getFilter();
        BlockState pavingState = RollerMovementBehaviour.getStateToPaveWith(filter);

        // Simulated Rollers replace the surface and clear only the configured
        // number of blocks in the contraption's local-up direction.
        for (int y = 1; y <= SimulatedBehaviorConfig.simulatedRollerClearHeadroomBlocks(); y++) {
            BlockPos target = position.relative(up, y);
            if (level.isLoaded(target) && canRollThrough(level, target)) {
                level.destroyBlock(target, true);
            }
        }

        if (pavingState.isAir()) {
            return;
        }
        boolean needsMaterial = SimulatedBehaviorConfig.simulatedRollerConsumesPavingMaterials()
            && !CREATIVE_ENCASED_ROLLER.equals(BuiltInRegistries.BLOCK.getKey(roller.getBlockState().getBlock()));
        tryPave(level, subLevel, filter, pavingState, position, needsMaterial);
    }

    private static boolean canRollThrough(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return BlockBreakingKineticBlockEntity.isBreakable(state, state.getDestroySpeed(level, pos))
            && !state.getCollisionShape(level, pos).isEmpty();
    }

    private static void tryPave(ServerLevel level, ServerSubLevel subLevel, ItemStack filter, BlockState toPlace,
                                 BlockPos target, boolean needsMaterial) {
        BlockState existing = level.getBlockState(target);
        if (existing.is(toPlace.getBlock())) {
            return;
        }
        // A roller paves by replacing its path surface. It must not, however,
        // overwrite unbreakable blocks such as bedrock.
        if (!existing.isAir() && !(existing.getBlock() instanceof LeavesBlock) && !existing.canBeReplaced()
            && !BlockBreakingKineticBlockEntity.isBreakable(existing, existing.getDestroySpeed(level, target))) {
            return;
        }
        if (needsMaterial && !consumeMaterial(level, subLevel, filter)) {
            return;
        }
        level.setBlockAndUpdate(target, toPlace);
    }

    /** Uses inventories carried by the same simulated contraption as the roller. */
    private static boolean consumeMaterial(ServerLevel level, ServerSubLevel subLevel, ItemStack filter) {
        if (filter.isEmpty()) {
            return false;
        }
        BoundingBox3ic bounds = subLevel.getPlot().getBoundingBox();
        for (BlockPos localPos : BlockPos.betweenClosed(
            bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ()
        )) {
            IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, localPos, null);
            if (inventory == null) {
                continue;
            }
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stored = inventory.getStackInSlot(slot);
                if (ItemStack.isSameItemSameComponents(stored, filter)) {
                    return !inventory.extractItem(slot, 1, false).isEmpty();
                }
            }
        }
        return false;
    }
}
