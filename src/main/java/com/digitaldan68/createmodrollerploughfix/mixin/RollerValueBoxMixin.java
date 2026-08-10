package com.digitaldan68.createmodrollerploughfix.mixin;

import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.digitaldan68.createmodrollerploughfix.SimulatedRedstoneLocking;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides Create's Roller Mode value box when the simulated lock replaces it. */
@Mixin(targets = "com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity$RollerValueBox")
public abstract class RollerValueBoxMixin {

    @Shadow
    private int hOffset;

    @Inject(method = "getLocalOffset", at = @At("HEAD"), cancellable = true)
    private void createModRollerPloughFix$hideModeOnSimulatedContraption(
        LevelAccessor level, BlockPos pos, BlockState state, CallbackInfoReturnable<Vec3> cir
    ) {
        if (hOffset != -3) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof RollerBlockEntity roller
            && SimulatedRedstoneLocking.isOnSimulatedContraption(roller)) {
            cir.setReturnValue(null);
        }
    }
}
