package net.smeh8.eighttech.event;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegistryObject;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.compat.EightTechPonderPlugin;
import net.smeh8.eighttech.material.Material;
import net.smeh8.eighttech.rendering.HullBakedModel;

import java.util.Map;

@Mod.EventBusSubscriber(modid = EightTech.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEventHandler {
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

    @SubscribeEvent
    public static void modifyBakingResults(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> modelMap = event.getModels();

        for (Material mat : Material.MATERIALS.values()) {
            Block hullBlock = null;

            if (mat.existingBlockRegistries != null && mat.existingBlockRegistries.containsKey("hull")) hullBlock = mat.existingBlockRegistries.get("hull").get();
            else if (mat.blockRegistries != null && mat.blockRegistries.containsKey("hull")) hullBlock = mat.blockRegistries.get("hull").get();

            if (hullBlock != null) {
                for (BlockState state : hullBlock.getStateDefinition().getPossibleStates()) {
                    ResourceLocation location = BlockModelShaper.stateToModelLocation(state);
                    BakedModel existingModel = modelMap.get(location);
                    if (existingModel != null && !(existingModel instanceof HullBakedModel)) {
                        modelMap.put(location, new HullBakedModel(existingModel));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void FMLClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            PonderIndex.addPlugin(new EightTechPonderPlugin());
        });
    }
}
