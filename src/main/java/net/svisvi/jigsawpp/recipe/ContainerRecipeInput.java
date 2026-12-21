package net.svisvi.jigsawpp.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * Since 1.21 recipes match a RecipeInput instead of a Container. The mod's recipes were matched
 * against a SimpleContainer, so this just reads the same slots from it.
 */
public record ContainerRecipeInput(Container container) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return container.getItem(index);
    }

    @Override
    public int size() {
        return container.getContainerSize();
    }
}
