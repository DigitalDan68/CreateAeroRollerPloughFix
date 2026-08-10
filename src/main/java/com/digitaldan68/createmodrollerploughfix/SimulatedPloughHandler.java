package com.digitaldan68.createmodrollerploughfix;

import com.digitaldan68.createmodrollerploughfix.config.SimulatedBehaviorConfig;
import com.mojang.authlib.GameProfile;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.UUID;

/** Reconstructs Create's Plough movement callback from the Sable-projected position. */
public final class SimulatedPloughHandler {

    private static final GameProfile PLOUGH_PROFILE = new GameProfile(
        UUID.fromString("9e2faded-eeee-4ec2-c314-dad129ae971d"), "Plough"
    );

    private SimulatedPloughHandler() {
    }

    public static BlockPos tick(SimulatedPloughBlockEntity plough, ServerSubLevel subLevel,
                                BlockPos previousWorldPos) {
        ServerLevel level = (ServerLevel) plough.getLevel();
        if (level == null || Sable.HELPER.getContaining(plough) != subLevel) {
            return previousWorldPos;
        }

        BlockPos worldPos = BlockPos.containing(
            Sable.HELPER.projectOutOfSubLevel(level, plough.getBlockPos().getCenter())
        );

        // Track position while disabled or locked so unlocking cannot process
        // any part of the path travelled while the Plough was inactive.
        if (!SimulatedBehaviorConfig.isSimulatedPloughEnabled()
            || SimulatedRedstoneLocking.isLocked(plough)) {
            return worldPos;
        }
        if (worldPos.equals(previousWorldPos)) {
            return previousWorldPos;
        }

        ploughWorldPosition(level, worldPos);
        return worldPos;
    }

    private static void ploughWorldPosition(ServerLevel level, BlockPos worldPos) {
        BlockPos below = worldPos.below();
        if (!level.isLoaded(below)) {
            return;
        }

        FakePlayer player = FakePlayerFactory.get(level, PLOUGH_PROFILE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_HOE));

        Vec3 center = Vec3.atCenterOf(worldPos);
        BlockHitResult hit = level.clip(new ClipContext(
            center, center.add(0, -1, 0), Block.OUTLINE, Fluid.NONE, player
        ));
        if (hit.getType() == HitResult.Type.BLOCK) {
            new ItemStack(Items.DIAMOND_HOE).useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        }
    }
}
