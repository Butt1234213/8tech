package net.smeh8.eighttech.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.smeh8.eighttech.material.Material;
import net.smeh8.eighttech.ponder.hull.HullScenes;

public class AllPonderScenes {
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);

        ItemProviderEntry<?>[] hulls = Material.MATERIALS.values().stream()
                .filter(material -> material.blockRegistries.containsKey("hull"))
                .map(material -> material.blockRegistries.get("hull"))
                .toArray(ItemProviderEntry<?>[]::new);

        HELPER.forComponents(hulls)
                .addStoryBoard("hull/base", HullScenes::baseHullScene);
    }
}
