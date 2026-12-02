package net.smeh8.eighttech.event;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.element.Compound;
import net.smeh8.eighttech.material.Material;

@Mod.EventBusSubscriber(modid = EightTech.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ItemTooltipEventHandler {
    @SubscribeEvent
    public static void materialTooltip(ItemTooltipEvent event) {
        Compound formula = Material.ITEM_FORMULAS.get(event.getItemStack().getItem());
        if (formula != null) event.getToolTip().add(
                Component.literal(formula.string())
                        .withStyle(ChatFormatting.YELLOW)
        );
    }
}
