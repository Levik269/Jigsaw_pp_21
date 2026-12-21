package net.svisvi.jigsawpp.item.init;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.item.armor.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * 1.20.1 armor items built anonymous ArmorMaterial instances. Since 1.20.5 ArmorMaterial is a record held
 * in a registry, so every former anonymous material is registered here under its old getName().
 * Defense comes from the armor class's getDefenseForType (unchanged formula); durability moved to Item.Properties.
 * Armor textures are still chosen by each item's getArmorTexture; the single layer only makes the armor layer render.
 */
public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> REGISTRY = DeferredRegister.create(Registries.ARMOR_MATERIAL, JigsawPpMod.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ALCOSHIRT = register("alcoshirt", AlcoshirtItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BEAVER = register("beaver", BeaverItem::getDefenseForType, 9,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(Tags.Items.LEATHERS), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BELLY = register("belly", BellyItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.villager.no"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BELLYJUNK = register("bellyjunk", BellyJunkItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.villager.no"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CHICK_MASK = register("chick_mask", ChickMaskItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CLOWN_NOSE = register("clown_nose", ClownNoseItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("jigsaw_pp:clown_horn")))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DOCTOR_HELMET = register("doctor_helmet", DoctorHelmetItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXPECTORATOR = register("expectorator", ExpectoratorItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GAS_MASK = register("gas_mask", GasMaskItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT = register("hazmat", HazmatItem::getDefenseForType, 9,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HITLER_NOSE = register("hitler_nose", HitlerNoseItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("jigsaw_pp:fart")))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JOKER_NOSE = register("joker_nose", JokerNoseItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("jigsaw_pp:clown_horn")))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JOTARO_HAT = register("jotaro_hat", JotaroHatItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JUNK = register("junk", JunkItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.villager.no"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MERCHANT_MASK = register("merchant_mask", MerchantMaskItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MILITARY_BOOTS = register("military_boots", MilitaryBootsItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ONION = register("onion", OnionItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PUDGE_APRON = register("pudge_apron", PudgeApronItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SLAVE = register("slave", SlaveItem::getDefenseForType, 9,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(Tags.Items.LEATHERS), 0f, 0.1f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> STRAPS = register("straps", StrapsItem::getDefenseForType, 9,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(Tags.Items.LEATHERS), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUICIDE_VEST = register("suicide_vest", SuicideVestItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TEETH = register("teeth", TeethItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> UNDERWEAR = register("underwear", UnderwearItem::getDefenseForType, 4,
            () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.armor.equip_leather"))),
            () -> Ingredient.of(), 0f, 0f);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, ToIntFunction<ArmorItem.Type> defense, int enchantmentValue,
                                                                     Supplier<Holder<SoundEvent>> equipSound, Supplier<Ingredient> repairIngredient,
                                                                     float toughness, float knockbackResistance) {
        return REGISTRY.register(name, () -> new ArmorMaterial(
                Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                    for (ArmorItem.Type type : new ArmorItem.Type[]{ArmorItem.Type.BOOTS, ArmorItem.Type.LEGGINGS, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.HELMET}) {
                        map.put(type, defense.applyAsInt(type));
                    }
                }),
                enchantmentValue, equipSound.get(), repairIngredient,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, name))),
                toughness, knockbackResistance));
    }

    /**
     * 1.20.1 ArmorItem called Properties#defaultDurability(material durability), i.e. Properties#durability(d):
     * maxDamage = d, maxStackSize = 1. A durability of 0 meant "not damageable". In 1.21 MAX_DAMAGE must be positive,
     * so 0 keeps only the stack size of 1, exactly like the old item.
     */
    public static Item.Properties durability(Item.Properties properties, int durability) {
        return durability > 0 ? properties.durability(durability) : properties.stacksTo(1);
    }

    public static void register(IEventBus eventBus) {
        REGISTRY.register(eventBus);
    }
}
