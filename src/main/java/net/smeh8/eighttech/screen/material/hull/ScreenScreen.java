package net.smeh8.eighttech.screen.material.hull;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.tier.VoltageTier;
import org.jetbrains.annotations.NotNull;

public class ScreenScreen extends AbstractContainerScreen<ScreenMenu> {
    private final ResourceLocation texture;

    public ScreenScreen(ScreenMenu pMenu, Inventory pPlayerInventory, Component pTitle, VoltageTier tier) {
        super(pMenu, pPlayerInventory, pTitle);

        this.texture = switch (tier) {
            default -> new ResourceLocation(EightTech.MOD_ID, "textures/gui/ulv_screen.png");
        };
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // overriding this method should get rid of the name and Inventory text

        guiGraphics.drawWordWrap(this.font, Component.literal("Structure not built..."), 12, 12, 140, 0x157017);
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.setShaderTexture(0, this.texture);

        // centers the gui
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        pGuiGraphics.blit(this.texture, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }
}
