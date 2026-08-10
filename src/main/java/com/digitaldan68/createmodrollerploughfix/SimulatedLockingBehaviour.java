package com.digitaldan68.createmodrollerploughfix;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * A separately identified scroll option for simulated redstone locking.
 *
 * Create normally permits only one ScrollValueBehaviour per block entity, and
 * its stock implementation stores every value under the same NBT key. Giving
 * this selector its own behaviour type and key prevents it from replacing the
 * Mechanical Roller's existing mode selector.
 */
public final class SimulatedLockingBehaviour extends ScrollOptionBehaviour<SimulatedLockingSetting> {

    public static final BehaviourType<SimulatedLockingBehaviour> TYPE =
        new BehaviourType<>("SimulatedLocking");
    private static final String NBT_KEY = "CreateModRollerPloughFixSimulatedLocking";

    public SimulatedLockingBehaviour(Component label, SmartBlockEntity blockEntity,
                                     ValueBoxTransform transform) {
        super(SimulatedLockingSetting.class, label, blockEntity, transform);
        value = SimulatedLockingSetting.ALWAYS_UNLOCKED.ordinal();
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    /**
     * The Roller already has a value-setting behaviour at network id 0.
     * Create routes selection packets by this id, independently of the
     * BehaviourType, so the simulated lock needs its own id on both sides.
     */
    @Override
    public int netId() {
        return 1;
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        nbt.putInt(NBT_KEY, value);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        if (nbt.contains(NBT_KEY)) {
            value = Mth.clamp(nbt.getInt(NBT_KEY), 0, SimulatedLockingSetting.values().length - 1);
        }
    }
}
