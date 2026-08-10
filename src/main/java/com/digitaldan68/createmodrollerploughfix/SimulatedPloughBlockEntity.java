package com.digitaldan68.createmodrollerploughfix;

import com.digitaldan68.createmodrollerploughfix.config.SimulatedBehaviorConfig;
import com.digitaldan68.createmodrollerploughfix.registry.ModBlockEntities;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Adds persistent locking settings and Sable actor ticking to Create's Plough block. */
public final class SimulatedPloughBlockEntity extends SmartBlockEntity
    implements BlockEntitySubLevelActor, SimulatedLockable {

    private BlockPos previousWorldPos = BlockPos.ZERO;
    private SimulatedLockingBehaviour lockingBehaviour;

    public SimulatedPloughBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIMULATED_PLOUGH.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        lockingBehaviour = SimulatedRedstoneLocking.create(this, new PloughLockValueBox(this));
        behaviours.add(lockingBehaviour);
    }

    @Override
    public void sable$tick(ServerSubLevel subLevel) {
        if (level == null || Sable.HELPER.getContaining(this) != subLevel) {
            return;
        }
        previousWorldPos = SimulatedPloughHandler.tick(this, subLevel, previousWorldPos);
    }

    @Override
    public boolean isSimulatedBehaviorLocked() {
        return SimulatedRedstoneLocking.isLocked(this, lockingBehaviour);
    }

    /** Places the selector in the center of the wooden panel above the Plough blade. */
    private static final class PloughLockValueBox extends CenteredSideValueBoxTransform {

        private PloughLockValueBox(SimulatedPloughBlockEntity blockEntity) {
            super((state, direction) -> Sable.HELPER.getContaining(blockEntity) != null
                && SimulatedBehaviorConfig.isSimulatedPloughEnabled()
                && direction == state.getValue(PloughBlock.FACING));
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(PloughBlock.FACING);
            return super.getLocalOffset(level, pos, state)
                .subtract(Vec3.atLowerCornerOf(facing.getNormal()).scale(12.75F / 16.0F));
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 10, 15.75);
        }

        @Override
        public float getScale() {
            return 0.35F;
        }
    }
}
