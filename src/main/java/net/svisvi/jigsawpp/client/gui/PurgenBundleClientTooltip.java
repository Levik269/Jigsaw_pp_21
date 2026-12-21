package net.svisvi.jigsawpp.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.svisvi.jigsawpp.item.ut.PurgenBundleTooltip;

/**
 * Client side of {@link PurgenBundleTooltip}: the 1.21 vanilla ClientBundleTooltip layout and sprites, with the
 * 1.20.1 rule for the blocked slot ("full" when the passed weight is >= 64).
 */
@OnlyIn(Dist.CLIENT)
public class PurgenBundleClientTooltip implements ClientTooltipComponent {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/background");
    private static final ResourceLocation BLOCKED_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/blocked_slot");
    private static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/slot");
    private static final int SLOT_W = 18;
    private static final int SLOT_H = 20;
    private final NonNullList<ItemStack> items;
    private final int weight;

    public PurgenBundleClientTooltip(PurgenBundleTooltip tooltip) {
        this.items = tooltip.items();
        this.weight = tooltip.weight();
    }

    @Override
    public int getHeight() {
        return this.backgroundHeight() + 4;
    }

    @Override
    public int getWidth(Font font) {
        return this.backgroundWidth();
    }

    private int backgroundWidth() {
        return this.gridSizeX() * SLOT_W + 2;
    }

    private int backgroundHeight() {
        return this.gridSizeY() * SLOT_H + 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        int i = this.gridSizeX();
        int j = this.gridSizeY();
        guiGraphics.blitSprite(BACKGROUND_SPRITE, x, y, this.backgroundWidth(), this.backgroundHeight());
        boolean flag = this.weight >= 64;
        int k = 0;

        for (int l = 0; l < j; l++) {
            for (int i1 = 0; i1 < i; i1++) {
                int j1 = x + i1 * SLOT_W + 1;
                int k1 = y + l * SLOT_H + 1;
                this.renderSlot(j1, k1, k++, flag, guiGraphics, font);
            }
        }
    }

    private void renderSlot(int x, int y, int itemIndex, boolean isBundleFull, GuiGraphics guiGraphics, Font font) {
        if (itemIndex >= this.items.size()) {
            guiGraphics.blitSprite(isBundleFull ? BLOCKED_SLOT_SPRITE : SLOT_SPRITE, x, y, 0, SLOT_W, SLOT_H);
        } else {
            ItemStack itemstack = this.items.get(itemIndex);
            guiGraphics.blitSprite(SLOT_SPRITE, x, y, 0, SLOT_W, SLOT_H);
            guiGraphics.renderItem(itemstack, x + 1, y + 1, itemIndex);
            guiGraphics.renderItemDecorations(font, itemstack, x + 1, y + 1);
            if (itemIndex == 0) {
                AbstractContainerScreen.renderSlotHighlight(guiGraphics, x + 1, y + 1, 0);
            }
        }
    }

    private int gridSizeX() {
        return Math.max(2, (int)Math.ceil(Math.sqrt((double)this.items.size() + 1.0)));
    }

    private int gridSizeY() {
        return (int)Math.ceil(((double)this.items.size() + 1.0) / (double)this.gridSizeX());
    }
}
