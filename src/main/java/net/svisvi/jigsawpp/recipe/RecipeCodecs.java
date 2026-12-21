package net.svisvi.jigsawpp.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Codecs that keep the 1.20.1 JSON format of the mod's own recipe types.
 */
public class RecipeCodecs {

    /**
     * "result" object. 1.20.1 read it with Forge CraftingHelper#getItemStack: "item", "count" (default 1, not checked,
     * the purgen_catalyst files use 0 = empty stack) and optional "nbt". Since 1.20.5 the item key is "id" and
     * "nbt" became "components"; the old "item" key is still accepted.
     */
    public static final Codec<ItemStack> RESULT = Codec.withAlternative(
            RecordCodecBuilder.create(i -> i.group(
                    BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(ItemStack::getItemHolder),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount),
                    DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
            ).apply(i, RecipeCodecs::makeStack)),
            RecordCodecBuilder.create(i -> i.group(
                    BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(ItemStack::getItemHolder),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount),
                    DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
            ).apply(i, RecipeCodecs::makeStack)));

    private static ItemStack makeStack(Holder<Item> item, int count, DataComponentPatch patch) {
        return new ItemStack(item, count, patch);
    }

    /**
     * "ingredients" array of which the serializer read exactly the first {@code size} entries with
     * Ingredient#fromJson (a shorter array failed to load).
     */
    public static Codec<NonNullList<Ingredient>> ingredients(int size) {
        return Ingredient.CODEC.listOf().flatXmap(list -> {
            if (list.size() < size) {
                return DataResult.error(() -> "Expected at least " + size + " ingredients, got " + list.size());
            }
            NonNullList<Ingredient> inputs = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < inputs.size(); i++) {
                inputs.set(i, list.get(i));
            }
            return DataResult.success(inputs);
        }, inputs -> DataResult.success(List.copyOf(inputs)));
    }

    /** 1.20.1 network form: int size, then each ingredient. */
    public static final StreamCodec<RegistryFriendlyByteBuf, NonNullList<Ingredient>> INGREDIENTS_STREAM_CODEC = StreamCodec.of(
            (buf, inputs) -> {
                buf.writeInt(inputs.size());
                for (Ingredient ingredient : inputs) {
                    Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
                }
            },
            buf -> {
                NonNullList<Ingredient> inputs = NonNullList.withSize(buf.readInt(), Ingredient.EMPTY);
                for (int i = 0; i < inputs.size(); i++) {
                    inputs.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
                }
                return inputs;
            });

    /** One entry of "potionStats": {"potion": name, "duration": int, "amplifier": int}. */
    public record PotionStat(String potion, int duration, int amplifier) {
        public static final Codec<PotionStat> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("potion").forGetter(PotionStat::potion),
                Codec.INT.fieldOf("duration").forGetter(PotionStat::duration),
                Codec.INT.fieldOf("amplifier").forGetter(PotionStat::amplifier)
        ).apply(i, PotionStat::new));
    }

    public static final Codec<List<PotionStat>> POTION_STATS = PotionStat.CODEC.listOf();

    /**
     * "fluid": {"fluid_name": id, "amount": int}. An unknown id gave the default fluid (empty) in 1.20.1 and does here too.
     */
    public static final Codec<FluidStack> FLUID = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("fluid_name").forGetter(f -> BuiltInRegistries.FLUID.getKey(f.getFluid())),
            Codec.INT.fieldOf("amount").forGetter(FluidStack::getAmount)
    ).apply(i, (id, amount) -> {
        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        return new FluidStack(fluid, amount);
    }));
}
