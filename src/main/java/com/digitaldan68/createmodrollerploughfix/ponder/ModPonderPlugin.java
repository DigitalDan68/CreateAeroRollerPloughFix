package com.digitaldan68.createmodrollerploughfix.ponder;

import com.digitaldan68.createmodrollerploughfix.CreateModRollerPloughFix;
import com.simibubi.create.AllBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return CreateModRollerPloughFix.MOD_ID;
    }


    @Override
    public void registerScenes(
            PonderSceneRegistrationHelper<ResourceLocation> helper
    ) {
        ResourceLocation roller =
                BuiltInRegistries.ITEM.getKey(
                        AllBlocks.MECHANICAL_ROLLER.asItem()
                );

        helper.addStoryBoard(
                roller,
                "roller_simulated",
                ModPonderScenes::roller
        );
    }
}