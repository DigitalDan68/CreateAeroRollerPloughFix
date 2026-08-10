package com.digitaldan68.createmodrollerploughfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        targets = "dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity",
        remap = false
)
public interface WheelMountBlockEntityAccessor {

    @Accessor("lastAngle")
    void rollerPloughFix$setLastAngle(double angle);

    @Accessor("angle")
    void rollerPloughFix$setAngle(double angle);
}