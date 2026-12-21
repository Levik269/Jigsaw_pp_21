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
import net.neoforged.neoforge.fluids.FluidStack;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.procedures.ut.LegacyPotionUtils;

import java.util.List;

public class PurgenFactoryRecipe implements Recipe<ContainerRecipeInput> {
    private final NonNullList<Ingredient> inputItems;
    private final ItemStack output;
    private final int purity; //K stands for K-oefficient
    private final int additionalTime;
    private final float malChance;
    private final ItemStack potionStack;
    private final FluidStack fluidStack;
    // the "potionStats" JSON array the potion stack was built from (kept so the recipe can be encoded again)
    private final List<RecipeCodecs.PotionStat> potionStats;


    public PurgenFactoryRecipe(NonNullList<Ingredient> inputItems, ItemStack output,
                               int p_purity, int p_additionalTime, float p_malChance, ItemStack p_potion, FluidStack p_fluidStack) {
        this(inputItems, output, p_purity, p_additionalTime, p_malChance, p_potion, p_fluidStack, List.of());
    }

    private PurgenFactoryRecipe(NonNullList<Ingredient> inputItems, ItemStack output,
                                int p_purity, int p_additionalTime, float p_malChance, ItemStack p_potion, FluidStack p_fluidStack,
                                List<RecipeCodecs.PotionStat> potionStats) {
        this.inputItems = inputItems;
        this.output = output;
        this.purity = p_purity;
        this.additionalTime = p_additionalTime;
        this.malChance = p_malChance;
        this.potionStack = p_potion;
        this.fluidStack = p_fluidStack;
        this.potionStats = potionStats;
    }

    @Override
    public boolean matches(ContainerRecipeInput pContainer, Level pLevel) {
        return false;
    }

    public boolean match(ContainerRecipeInput pContainer, FluidStack fluid, Level pLevel){
        if(pLevel.isClientSide()){
            return false;
        }
        return inputItems.get(0).test(pContainer.getItem(0))
                && inputItems.get(1).test(pContainer.getItem(1))
                && FluidStack.isSameFluidSameComponents(fluidStack, fluid) && fluidStack.getAmount() <= fluid.getAmount();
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
    public int getPurity(RegistryAccess pRegistryAccess){
        return purity;
    }
    public int getAdditionalTime(RegistryAccess pRegistryAccess){
        return additionalTime;
    }
    public float getMalChance(RegistryAccess pRegistryAccess){
        return malChance;
    }

    public ItemStack getPotionStack() {
        return potionStack;
    }
    public FluidStack getFluidStack(){
        return fluidStack;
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

    public static class Type implements RecipeType<PurgenFactoryRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "purgen_factory";

    }
    public static class Serializer implements RecipeSerializer<PurgenFactoryRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "purgen_factory");

        // JSON as in 1.20.1: "purity" (int, stored * 4), "additionalTime" (int), "malChance" (float), "result",
        // "fluid" {"fluid_name", "amount"}, "ingredients" (first two entries), "potionStats"
        public static final MapCodec<PurgenFactoryRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.fieldOf("purity").forGetter(r -> r.purity / 4),
                Codec.INT.fieldOf("additionalTime").forGetter(r -> r.additionalTime),
                Codec.FLOAT.fieldOf("malChance").forGetter(r -> r.malChance),
                RecipeCodecs.RESULT.fieldOf("result").forGetter(r -> r.output),
                RecipeCodecs.FLUID.fieldOf("fluid").forGetter(r -> r.fluidStack),
                RecipeCodecs.ingredients(2).fieldOf("ingredients").forGetter(r -> r.inputItems),
                RecipeCodecs.POTION_STATS.fieldOf("potionStats").forGetter(r -> r.potionStats)
        ).apply(i, (purity, additionalTime, malChance, output, fstack, inputs, potionStats) ->
                new PurgenFactoryRecipe(inputs, output, purity * 4, additionalTime, malChance, ParsePotion.parseFromJson(potionStats), fstack, potionStats)));

        /*
         * Network order of 1.20.1. Note: toNetwork wrote purity and additionalTime with writeFloat but fromNetwork
         * read them with readInt (original bug, see PORTING.md). Kept as is: same byte count, so the stream stays
         * aligned, the client just gets the float bits as ints.
         */
        public static final StreamCodec<RegistryFriendlyByteBuf, PurgenFactoryRecipe> STREAM_CODEC = StreamCodec.of(
                (pBuffer, pRecipe) -> {
                    RecipeCodecs.INGREDIENTS_STREAM_CODEC.encode(pBuffer, pRecipe.inputItems);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(pBuffer, pRecipe.getResultItem(null));
                    pBuffer.writeFloat(pRecipe.getPurity(null));
                    pBuffer.writeFloat(pRecipe.getAdditionalTime(null));
                    pBuffer.writeFloat(pRecipe.getMalChance(null));
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(pBuffer, pRecipe.getPotionStack());
                    FluidStack.OPTIONAL_STREAM_CODEC.encode(pBuffer, pRecipe.getFluidStack());
                },
                pBuffer -> {
                    NonNullList<Ingredient> inputs = RecipeCodecs.INGREDIENTS_STREAM_CODEC.decode(pBuffer);
                    ItemStack output = ItemStack.OPTIONAL_STREAM_CODEC.decode(pBuffer);
                    int purity = pBuffer.readInt();
                    int additionalTime = pBuffer.readInt();
                    float malChance = pBuffer.readFloat();
                    ItemStack potion = ItemStack.OPTIONAL_STREAM_CODEC.decode(pBuffer);
                    FluidStack fstack = FluidStack.OPTIONAL_STREAM_CODEC.decode(pBuffer);
                    return new PurgenFactoryRecipe(inputs, output, purity, additionalTime, malChance, potion, fstack);
                });

        @Override
        public MapCodec<PurgenFactoryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PurgenFactoryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
