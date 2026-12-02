package net.smeh8.eighttech.event;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.block.material.hull.HullBakedModel;
import net.smeh8.eighttech.material.Material;

import java.util.Map;

@Mod.EventBusSubscriber(modid = EightTech.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModifyBakingResultEvent {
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
}
