package com.digitaldan68.createmodrollerploughfix.mixin;

import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.digitaldan68.createmodrollerploughfix.SimulatedRedstoneLocking;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces the normal Roller Mode selector only while the Roller is simulated. */
@Mixin(value = ScrollValueBehaviour.class, remap = false)
public abstract class ScrollValueBehaviourMixin {

    @Shadow
    protected int min;

    @Shadow
    protected int max;

    /**
     * ScrollValueBehaviour reads its saved integer directly instead of going
     * through setValue(), so a world can retain a mode supplied by an addon
     * that is no longer installed. Respect the selector's runtime range:
     * Steam 'n' Rails expands it to include Replace Tracks, while plain
     * Create does not.
     */
    @Inject(method = "read", at = @At("TAIL"), remap = false)
    private void createModRollerPloughFix$repairUnavailableRollerMode(
        CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci
    ) {
        ScrollValueBehaviour behaviour = (ScrollValueBehaviour) (Object) this;
        if (behaviour.blockEntity instanceof RollerBlockEntity roller
            && roller.mode == behaviour) {
            behaviour.value = Mth.clamp(behaviour.value, min, max);
        }
    }

    @Inject(method = "isActive", at = @At("HEAD"), cancellable = true, remap = false)
    private void createModRollerPloughFix$hideNormalModeWhileSimulated(
        CallbackInfoReturnable<Boolean> cir
    ) {
        ScrollValueBehaviour behaviour = (ScrollValueBehaviour) (Object) this;
        if (behaviour.blockEntity instanceof RollerBlockEntity roller
            && roller.mode == behaviour
            && SimulatedRedstoneLocking.isOnSimulatedContraption(roller)) {
            cir.setReturnValue(false);
        }
    }
}
