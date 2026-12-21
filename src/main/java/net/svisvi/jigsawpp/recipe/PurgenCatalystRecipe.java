package net.svisvi.jigsawpp.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.procedures.ut.LegacyPotionUtils;

import java.util.List;

public class PurgenCatalystRecipe implements Recipe<ContainerRecipeInput> {
    private final NonNullList<Ingredient> inputItems;
    private final ItemStack output;
    private final float purityK; //K stands for K-oefficient
    private final float additionalTimeK;
    private final float malChanceK;
    private final ItemStack potionStack;
    // the "potionStats" JSON array the potion stack was built from (kept so the recipe can be encoded again)
    private final List<RecipeCodecs.PotionStat> potionStats;


    public PurgenCatalystRecipe(NonNullList<Ingredient> inputItems, ItemStack output,
                                float p_purityK, float p_additionalTimeK, float p_malChanceK, ItemStack p_potion) {
        this(inputItems, output, p_purityK, p_additionalTimeK, p_malChanceK, p_potion, List.of());
    }

    private PurgenCatalystRecipe(NonNullList<Ingredient> inputItems, ItemStack output,
                                 float p_purityK, float p_additionalTimeK, float p_malChanceK, ItemStack p_potion, List<RecipeCodecs.PotionStat> potionStats) {
        this.inputItems = inputItems;
        this.output = output;
        this.purityK = p_purityK;
        this.additionalTimeK = p_additionalTimeK;
        this.malChanceK = p_malChanceK;
        this.potionStack = p_potion;
        this.potionStats = potionStats;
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
    public float getPurityK(RegistryAccess pRegistryAccess){
        return purityK;
    }
    public float getAdditionalTimeK(RegistryAccess pRegistryAccess){
        return additionalTimeK;
    }
    public float getMalChanceK(RegistryAccess pRegistryAccess){
        return malChanceK;
    }

    public ItemStack getPotionStack() {
        return potionStack;
    }

    public List<MobEffectInstance> getEffects(){
        return LegacyPotionUtils.getMobEffects(potionStack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<PurgenCatalystRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "purgen_catalyst";

    }
    public static class Serializer implements RecipeSerializer<PurgenCatalystRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "purgen_catalyst");

        // JSON as in 1.20.1: "purity", "additionalTime", "malChance" (floats), "result", "ingredients" (first entry), "potionStats"
        public static final MapCodec<PurgenCatalystRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.FLOAT.fieldOf("purity").forGetter(r -> r.purityK),
                Codec.FLOAT.fieldOf("additionalTime").forGetter(r -> r.additionalTimeK),
                Codec.FLOAT.fieldOf("malChance").forGetter(r -> r.malChanceK),
                RecipeCodecs.RESULT.fieldOf("result").forGetter(r -> r.output),
                RecipeCodecs.ingredients(1).fieldOf("ingredients").forGetter(r -> r.inputItems),
                RecipeCodecs.POTION_STATS.fieldOf("potionStats").forGetter(r -> r.potionStats)
        ).apply(i, (purityK, additionalTimeK, malChanceK, output, inputs, potionStats) ->
                new PurgenCatalystRecipe(inputs, output, purityK, additionalTimeK, malChanceK, ParsePotion.parseFromJson(potionStats), potionStats)));

        // network order of 1.20.1: ingredients, result, purity, additionalTime, malChance, potion stack
        public static final StreamCodec<RegistryFriendlyByteBuf, PurgenCatalystRecipe> STREAM_CODEC = StreamCodec.of(
                (pBuffer, pRecipe) -> {
                    RecipeCodecs.INGREDIENTS_STREAM_CODEC.encode(pBuffer, pRecipe.inputItems);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(pBuffer, pRecipe.getResultItem(null));
                    pBuffer.writeFloat(pRecipe.getPurityK(null));
                    pBuffer.writeFloat(pRecipe.getAdditionalTimeK(null));
                    pBuffer.writeFloat(pRecipe.getMalChanceK(null));
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(pBuffer, pRecipe.getPotionStack());
                },
                pBuffer -> {
                    NonNullList<Ingredient> inputs = RecipeCodecs.INGREDIENTS_STREAM_CODEC.decode(pBuffer);
                    ItemStack output = ItemStack.OPTIONAL_STREAM_CODEC.decode(pBuffer);
                    float purityK = pBuffer.readFloat();
                    float additionalTimeK = pBuffer.readFloat();
                    float malChanceK = pBuffer.readFloat();
                    ItemStack potion = ItemStack.OPTIONAL_STREAM_CODEC.decode(pBuffer);
                    return new PurgenCatalystRecipe(inputs, output, purityK, additionalTimeK, malChanceK, potion);
                });

        @Override
        public MapCodec<PurgenCatalystRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PurgenCatalystRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
