package net.svisvi.jigsawpp.item.ut;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 PurgenBundleItem returned vanilla BundleTooltip(items, weight). The 1.21 vanilla BundleTooltip only takes
 * BundleContents and decides "full" from the vanilla bundle weight, so the purgen bundle keeps its own data here.
 */
public record PurgenBundleTooltip(NonNullList<ItemStack> items, int weight) implements TooltipComponent {
}
