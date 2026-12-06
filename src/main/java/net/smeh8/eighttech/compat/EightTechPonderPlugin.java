package net.smeh8.eighttech.compat;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.ponder.AllPonderScenes;


public class EightTechPonderPlugin implements PonderPlugin {
    @Override
    public @NotNull String getModId() {
        return EightTech.MOD_ID;
    }

    @Override
    public void registerScenes(@NotNull PonderSceneRegistrationHelper<ResourceLocation> helper) {
        AllPonderScenes.register(helper);
    }
}
