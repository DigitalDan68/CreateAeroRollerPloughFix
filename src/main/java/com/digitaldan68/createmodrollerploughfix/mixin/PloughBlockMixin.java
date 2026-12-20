package com.digitaldan68.createmodrollerploughfix.mixin;

import com.digitaldan68.createmodrollerploughfix.registry.ModBlockEntities;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Gives the Mechanical Plough a block entity for its simulated-only lock selector. */
@Mixin(PloughBlock.class)
public abstract class PloughBlockMixin implements EntityBlock {

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        // Addon variants can inherit this factory without being registered for our type.
        BlockEntityType<?> type = ModBlockEntities.SIMULATED_PLOUGH.get();
        return type.isValid(state) ? type.create(pos, state) : null;
    }
}
