package net.svisvi.jigsawpp.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.svisvi.jigsawpp.JigsawPpMod;

public class ElephantingRecipe implements Recipe<ContainerRecipeInput> {
    private final NonNullList<Ingredient> inputItems;
    private final ItemStack output;

    // 1.20.1 also took the recipe id; since 1.20.2 the id lives in RecipeHolder
    public ElephantingRecipe(NonNullList<Ingredient> inputItems, ItemStack output) {
        this.inputItems = inputItems;
        this.output = output;
    }

    @Override
    public boolean matches(ContainerRecipeInput pContainer, Level pLevel) {
        if(pLevel.isClientSide()){
            return false;
        }
        return inputItems.get(0).test(pContainer.getItem(0));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return inputItems;
    }

    @Override
    public ItemStack assemble(ContainerRecipeInput pContainer, HolderLookup.Provider pRegistryAccess) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider pRegistryAccess) {
        return output.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<ElephantingRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "elephanting";

    }
    public static class Serializer implements RecipeSerializer<ElephantingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "elephanting");

        // JSON: "ingredients" (first entry used), "result"
        public static final MapCodec<ElephantingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                RecipeCodecs.ingredients(1).fieldOf("ingredients").forGetter(r -> r.inputItems),
                RecipeCodecs.RESULT.fieldOf("result").forGetter(r -> r.output)
        ).apply(i, ElephantingRecipe::new));

        // network: int size + ingredients, then the result stack (1.20.1 order)
        public static final StreamCodec<RegistryFriendlyByteBuf, ElephantingRecipe> STREAM_CODEC = StreamCodec.composite(
                RecipeCodecs.INGREDIENTS_STREAM_CODEC, r -> r.inputItems,
                ItemStack.OPTIONAL_STREAM_CODEC, r -> r.getResultItem(null),
                ElephantingRecipe::new);

        @Override
        public MapCodec<ElephantingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ElephantingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
