package com.digitaldan68.createmodrollerploughfix.ponder;

import com.digitaldan68.createmodrollerploughfix.mixin.WheelMountBlockEntityAccessor;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.instruction.TickingInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

public class WheelMountAnimationInstruction extends TickingInstruction {

    private final List<BlockPos> wheelMounts;
    private final double radiansPerTick;

    private double angle;

    public WheelMountAnimationInstruction(
            List<BlockPos> wheelMounts,
            double radiansPerTick,
            int duration
    ) {
        /*
         * false means this instruction does not block other instructions.
         * That allows it to run alongside moveSection().
         */
        super(false, duration);

        this.wheelMounts = List.copyOf(wheelMounts);
        this.radiansPerTick = radiansPerTick;
    }

    @Override
    public void reset(PonderScene scene) {
        super.reset(scene);
        angle = 0;
    }

    @Override
    public void tick(PonderScene scene) {
        if (remainingTicks == totalTicks) {
            System.out.println("========== PONDER BLOCK ENTITIES ==========");

            for (BlockPos searchPosition : BlockPos.betweenClosed(
                    3, 1, 3,
                    7, 3, 6
            )) {
                BlockEntity found =
                        scene.getWorld().getBlockEntity(searchPosition);

                if (found != null) {
                    System.out.println(
                            searchPosition.immutable()
                                    + " -> "
                                    + found.getClass().getName()
                    );
                }
            }

            System.out.println("===========================================");
        }

        double previousAngle = angle;
        angle += radiansPerTick;

        for (BlockPos position : wheelMounts) {
            BlockEntity blockEntity =
                    scene.getWorld().getBlockEntity(position);

            /*
             * Print the result only on the first animation tick.
             */
            if (remainingTicks == totalTicks) {
                System.out.println(
                        "[Roller Ponder] Position: " + position
                                + ", block entity: "
                                + (blockEntity == null
                                ? "null"
                                : blockEntity.getClass().getName())
                                + ", accessor applied: "
                                + (blockEntity instanceof WheelMountBlockEntityAccessor)
                );
            }

            if (blockEntity instanceof WheelMountBlockEntityAccessor wheel) {
                wheel.rollerPloughFix$setLastAngle(previousAngle);
                wheel.rollerPloughFix$setAngle(angle);
            }
        }

        super.tick(scene);
    }
}