package net.smeh8.eighttech.event;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.element.Compound;
import net.smeh8.eighttech.material.Material;
import net.smeh8.eighttech.rendering.BlockHighlightRenderer;

@Mod.EventBusSubscriber(modid = EightTech.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeClientEventHandler {
    @SubscribeEvent
    public static void materialTooltip(ItemTooltipEvent event) {
        Compound formula = Material.ITEM_FORMULAS.get(event.getItemStack().getItem());
        if (formula != null) event.getToolTip().add(
                Component.literal(formula.string())
                        .withStyle(ChatFormatting.YELLOW)
        );
    }

    @SubscribeEvent
    public static void renderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.hitResult instanceof BlockHitResult target)) return;

        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        BlockHighlightRenderer.renderBlockHighlightGrid(
                event.getPoseStack(),
                event.getCamera(),
                target,
                bufferSource,
                event.getPartialTick()
        );
        bufferSource.endBatch(RenderType.lines());
    }
}
