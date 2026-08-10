package com.digitaldan68.createmodrollerploughfix.ponder;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.minecraft.core.BlockPos;

import java.util.List;

public final class WheelMountPonderAnimation {

    private WheelMountPonderAnimation() {
    }

    public static void rotate(
            SceneBuilder scene,
            List<BlockPos> wheelMounts,
            double radiansPerTick,
            int duration
    ) {
        scene.addInstruction(
                new WheelMountAnimationInstruction(
                        wheelMounts,
                        radiansPerTick,
                        duration
                )
        );
    }
}