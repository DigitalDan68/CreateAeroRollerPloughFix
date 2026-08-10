package com.digitaldan68.createmodrollerploughfix;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** Matches the Swivel Bearing's four redstone locking modes and ordering. */
public enum SimulatedLockingSetting implements INamedIconOptions {
    ALWAYS_LOCKED(AllIcons.I_CONFIG_LOCKED, "always_locked"),
    UNPOWERED_LOCKED(AllIcons.I_CONFIG_LOCKED, "unpowered_locked"),
    POWERED_LOCKED(AllIcons.I_CONFIG_UNLOCKED, "powered_locked"),
    ALWAYS_UNLOCKED(AllIcons.I_CONFIG_UNLOCKED, "always_unlocked");

    private final AllIcons icon;
    private final String translationKey;

    SimulatedLockingSetting(AllIcons icon, String name) {
        this.icon = icon;
        this.translationKey = CreateModRollerPloughFix.MOD_ID + ".simulated_locking." + name;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }

    /** Uses the same truth table as the Swivel Bearing's LockingSetting. */
    public boolean shouldLock(int signal) {
        if (this == ALWAYS_UNLOCKED) {
            return false;
        }
        if (this == ALWAYS_LOCKED) {
            return true;
        }
        return signal > 0 != (this == UNPOWERED_LOCKED);
    }
}
