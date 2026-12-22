package net.svisvi.jigsawpp.gametest.client;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.item.init.ModItems;

import java.util.List;
import java.util.Optional;

/**
 * Port check, test source set only (runClientTest with JEI): logs what JEI's crafting category lays out as the
 * output of the paddle and arm recipes ("[jeicheck] ..." lines in run/logs/latest.log).
 */
@JeiPlugin
public class PortCheckJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "port_check");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        // JEI finishes creating its runtime after this call returns, and laying out a recipe needs it: check 20 client ticks later
        int[] ticks = {0};
        net.neoforged.bus.api.IEventBus bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        java.util.function.Consumer<net.neoforged.neoforge.client.event.ClientTickEvent.Post>[] listener = new java.util.function.Consumer[1];
        listener[0] = event -> {
            if (++ticks[0] == 20) {
                bus.unregister(listener[0]);
                runChecks(runtime);
            }
        };
        bus.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, listener[0]);
    }

    private static void runChecks(IJeiRuntime runtime) {
        IRecipeManager manager = runtime.getRecipeManager();
        IFocusFactory focuses = runtime.getJeiHelpers().getFocusFactory();
        IRecipeCategory<RecipeHolder<CraftingRecipe>> category = manager.getRecipeCategory(RecipeTypes.CRAFTING);
        check(manager, focuses, category, "crafting/paddle_recipe", new ItemStack(ModItems.PADDLE.get()));
        check(manager, focuses, category, "crafting/arm", new ItemStack(ModItems.ARM.get()));
    }

    private static void check(IRecipeManager manager, IFocusFactory focuses, IRecipeCategory<RecipeHolder<CraftingRecipe>> category, String path, ItemStack output) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, path);
        // The same lookup JEI does when the player presses R (show recipes) on the item.
        Optional<RecipeHolder<CraftingRecipe>> found = manager.createRecipeLookup(RecipeTypes.CRAFTING)
                .limitFocus(List.of(focuses.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, output)))
                .get()
                .filter(holder -> holder.id().equals(id))
                .findFirst();
        if (found.isEmpty()) {
            JigsawPpMod.LOGGER.error("[jeicheck] {}: not found by output focus {}", id, output);
            return;
        }
        Optional<IRecipeLayoutDrawable<RecipeHolder<CraftingRecipe>>> layout =
                manager.createRecipeLayoutDrawable(category, found.get(), focuses.getEmptyFocusGroup());
        if (layout.isEmpty()) {
            JigsawPpMod.LOGGER.error("[jeicheck] {}: JEI could not lay out the recipe", id);
            return;
        }
        List<IRecipeSlotView> outputs = layout.get().getRecipeSlotsView().getSlotViews(RecipeIngredientRole.OUTPUT);
        for (IRecipeSlotView slot : outputs) {
            ItemStack shown = slot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
            JigsawPpMod.LOGGER.info("[jeicheck] {}: output slot shows {} x{}", id, shown.getItem(), shown.getCount());
        }
        if (outputs.isEmpty()) {
            JigsawPpMod.LOGGER.error("[jeicheck] {}: no output slot", id);
        }
    }
}
