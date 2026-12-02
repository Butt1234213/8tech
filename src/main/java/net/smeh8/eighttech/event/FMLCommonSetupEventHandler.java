package net.smeh8.eighttech.event;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import net.minecraftforge.registries.RegistryObject;
import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.material.Material;

import java.util.Map;

@EventBusSubscriber(modid = EightTech.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FMLCommonSetupEventHandler {
    @SubscribeEvent
    public static void RegisterMaterialTooltips(FMLCommonSetupEvent event) {
        for (Map.Entry<String, Material> entry : Material.MATERIALS.entrySet()) {
            Material mat = entry.getValue();
            if (mat.existingItemRegistries != null) for (Map.Entry<String, RegistryObject<? extends Item>> registry : mat.existingItemRegistries.entrySet()) {
                Material.ITEM_FORMULAS.put(registry.getValue().get(), mat.formula);
            }
            if (mat.existingBlockRegistries != null) for (Map.Entry<String, RegistryObject<? extends Block>> registry : mat.existingBlockRegistries.entrySet()) {
                Material.ITEM_FORMULAS.put(registry.getValue().get().asItem(), mat.formula);
            }
        }
    }
}
