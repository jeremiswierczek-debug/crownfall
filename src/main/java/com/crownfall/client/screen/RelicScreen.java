package com.crownfall.client.screen;

import com.crownfall.Crownfall;
import com.crownfall.menu.RelicMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class RelicScreen extends AbstractContainerScreen<RelicMenu> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/gui/relic_menu.png");
    private int ticks;

    public RelicScreen(RelicMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        // pulsing glow behind the relic slot
        float pulse = 0.5f + 0.5f * Mth.sin((ticks + partialTick) * 0.12f);
        int a = (int) (40 + 50 * pulse);
        int cx = this.leftPos + RelicMenu.RELIC_X + 8, cy = this.topPos + RelicMenu.RELIC_Y + 8;
        g.fill(cx - 12, cy - 12, cx + 12, cy + 12, (a << 24) | 0xB070FF);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xE8D7FF, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xB9A8D0, false);
        ItemStack relic = this.menu.getSlot(0).getItem();
        Component line = relic.isEmpty()
                ? Component.translatable("container.crownfall.relics.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable(relic.getDescriptionId() + ".effect").withStyle(ChatFormatting.LIGHT_PURPLE);
        g.drawString(this.font, line, (this.imageWidth - this.font.width(line)) / 2, 58, 0xFFFFFF, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}
