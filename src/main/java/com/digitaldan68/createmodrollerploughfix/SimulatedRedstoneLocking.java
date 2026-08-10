package com.digitaldan68.createmodrollerploughfix;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Shared construction and evaluation for Roller and Plough locking controls. */
public final class SimulatedRedstoneLocking {

    private static final Component TITLE = Component.translatable(
        CreateModRollerPloughFix.MOD_ID + ".simulated_locking.title"
    );

    private SimulatedRedstoneLocking() {
    }

    public static SimulatedLockingBehaviour create(
        SmartBlockEntity blockEntity, ValueBoxTransform transform
    ) {
        return new SimulatedLockingBehaviour(TITLE, blockEntity, transform);
    }

    public static boolean isLocked(
        SmartBlockEntity blockEntity, SimulatedLockingBehaviour behaviour
    ) {
        if (behaviour == null || blockEntity.getLevel() == null) {
            return true;
        }
        int signal = blockEntity.getLevel().getBestNeighborSignal(blockEntity.getBlockPos());
        return behaviour.get().shouldLock(signal);
    }

    public static boolean isLocked(Object actor) {
        return actor instanceof SimulatedLockable lockable && lockable.isSimulatedBehaviorLocked();
    }

    public static boolean isOnSimulatedContraption(BlockEntity blockEntity) {
        if (blockEntity.getLevel() == null) {
            return false;
        }
        if (Sable.HELPER.getContaining(blockEntity) != null) {
            return true;
        }
        SubLevelContainer container = SubLevelContainer.getContainer(blockEntity.getLevel());
        if (container == null) {
            return false;
        }
        for (SubLevel subLevel : container.getAllSubLevels()) {
            for (BlockEntitySubLevelActor actor : subLevel.getPlot().getBlockEntityActors()) {
                if (actor == blockEntity) {
                    return true;
                }
            }
        }
        return false;
    }
}
