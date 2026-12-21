package net.svisvi.jigsawpp.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.svisvi.jigsawpp.JigsawPpMod;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, JigsawPpMod.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElephantingRecipe>> ELEPHANTING_SERIALIZER =
            SERIALIZERS.register("elephanting", () -> ElephantingRecipe.Serializer.INSTANCE);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PurgenCatalystRecipe>> PURGEN_CATALYST_SERIALIZER =
            SERIALIZERS.register("purgen_catalyst", () -> PurgenCatalystRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PurgenFactoryRecipe>> PURGEN_FACTORY_SERIALIZER =
            SERIALIZERS.register("purgen_factory", () -> PurgenFactoryRecipe.Serializer.INSTANCE);
    // 1.21.1 port: minecraft:crafting_shaped with an unchecked result count (paddle, arm), see ShapedOverstackRecipe.
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapedOverstackRecipe>> SHAPED_OVERSTACK_SERIALIZER =
            SERIALIZERS.register("crafting_shaped_overstack", () -> ShapedOverstackRecipe.Serializer.INSTANCE);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
