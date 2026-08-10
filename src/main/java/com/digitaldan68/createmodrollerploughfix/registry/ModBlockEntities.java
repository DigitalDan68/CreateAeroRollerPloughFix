package com.digitaldan68.createmodrollerploughfix.registry;

import com.digitaldan68.createmodrollerploughfix.CreateModRollerPloughFix;
import com.digitaldan68.createmodrollerploughfix.SimulatedPloughBlockEntity;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {

    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(
        Registries.BLOCK_ENTITY_TYPE, CreateModRollerPloughFix.MOD_ID
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimulatedPloughBlockEntity>>
        SIMULATED_PLOUGH = BLOCK_ENTITY_TYPES.register("simulated_plough", () -> BlockEntityType.Builder.of(
            SimulatedPloughBlockEntity::new, AllBlocks.MECHANICAL_PLOUGH.get()
        ).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
