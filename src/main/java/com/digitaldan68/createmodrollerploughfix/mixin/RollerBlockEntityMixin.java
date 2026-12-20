package com.digitaldan68.createmodrollerploughfix.mixin;

import com.digitaldan68.createmodrollerploughfix.SimulatedLockable;
import com.digitaldan68.createmodrollerploughfix.SimulatedLockingBehaviour;
import com.digitaldan68.createmodrollerploughfix.SimulatedLockingSetting;
import com.digitaldan68.createmodrollerploughfix.SimulatedRedstoneLocking;
import com.digitaldan68.createmodrollerploughfix.SimulatedRollerHandler;
import com.digitaldan68.createmodrollerploughfix.config.SimulatedBehaviorConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(RollerBlockEntity.class)
public abstract class RollerBlockEntityMixin extends SmartBlockEntity
    implements BlockEntitySubLevelActor, SimulatedLockable {

    @Unique
    private Vec3 sable$previousWorldPos;
    @Unique
    private SimulatedLockingBehaviour createModRollerPloughFix$lockingBehaviour;

    public RollerBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void createModRollerPloughFix$addLockingBehaviour(List<BlockEntityBehaviour> behaviours,
                                                               CallbackInfo ci) {
        RollerBlockEntity roller = (RollerBlockEntity) (Object) this;
        createModRollerPloughFix$lockingBehaviour = SimulatedRedstoneLocking.create(
            roller, new RollerLockValueBox(roller)
        );
        behaviours.add(createModRollerPloughFix$lockingBehaviour);
    }

    @Inject(method = {"searchForSharedValues", "shareValuesToAdjacent"}, at = @At("HEAD"), cancellable = true)
    private void createModRollerPloughFix$controlAdjacentSettingSynchronization(CallbackInfo ci) {
        RollerBlockEntity roller = (RollerBlockEntity) (Object) this;
        if (SimulatedRedstoneLocking.isOnSimulatedContraption(roller)
            && !SimulatedBehaviorConfig.synchronizeAdjacentRollerSettings()) {
            ci.cancel();
        }
    }

    @Override
    public void sable$tick(ServerSubLevel subLevel) {
        if (this.level == null || Sable.HELPER.getContaining(this) != subLevel) {
            sable$previousWorldPos = null;
            return;
        }
        sable$previousWorldPos = SimulatedRollerHandler.tick(
            (RollerBlockEntity) (Object) this, subLevel, sable$previousWorldPos
        );
    }

    @Override
    public boolean isSimulatedBehaviorLocked() {
        return SimulatedRedstoneLocking.isLocked(this, createModRollerPloughFix$lockingBehaviour);
    }

    /** Reuses the normal Roller Mode position while the Roller is simulated. */
    @Unique
    private static final class RollerLockValueBox extends ValueBoxTransform {

        private final RollerBlockEntity roller;

        private RollerLockValueBox(RollerBlockEntity roller) {
            this.roller = roller;
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack poseStack) {
            Direction facing = state.getValue(RollerBlock.FACING);
            float angle = AngleHelper.horizontalAngle(facing) + 180;
            TransformStack.of(poseStack)
                .rotateYDegrees(angle)
                .rotateXDegrees(90);
        }

        @Override
        public boolean testHit(LevelAccessor level, BlockPos pos, BlockState state, Vec3 localHit) {
            Vec3 offset = getLocalOffset(level, pos, state);
            return offset != null && localHit.distanceTo(offset) < getScale() / 3;
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            if (!SimulatedRedstoneLocking.isOnSimulatedContraption(roller)) {
                return null;
            }
            Direction facing = state.getValue(RollerBlock.FACING);
            float angle = AngleHelper.horizontalAngle(facing) + 180;
            // A half-pixel lift avoids Sable depth occlusion without leaving
            // the indicator visibly floating above the Roller surface.
            return VecHelper.rotateCentered(VecHelper.voxelSpace(5, 16, 11), angle, Direction.Axis.Y);
        }

        @Override
        public float getScale() {
            return 0.35F;
        }
    }
}
