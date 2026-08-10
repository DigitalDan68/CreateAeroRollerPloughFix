package com.digitaldan68.createmodrollerploughfix.mixin;

import com.digitaldan68.createmodrollerploughfix.SimulatedLockingBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ensures the simulated lock uses its selected Swivel Bearing icon on the block. */
@Mixin(value = ScrollOptionBehaviour.class, remap = false)
public abstract class ScrollOptionBehaviourMixin {

    @Inject(method = "getIconForSelected", at = @At("HEAD"), cancellable = true, remap = false)
    private void createModRollerPloughFix$renderSelectedLockIndicator(
        CallbackInfoReturnable<INamedIconOptions> cir
    ) {
        if ((Object) this instanceof SimulatedLockingBehaviour locking) {
            cir.setReturnValue(locking.get());
        }
    }
}
