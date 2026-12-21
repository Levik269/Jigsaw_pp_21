package net.svisvi.jigsawpp.enchantment;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.svisvi.jigsawpp.JigsawPpMod;

/**
 * Enchantments are a datapack registry since 1.21. purgen_armor_piercing is defined in
 * data/jigsaw_pp/enchantment/purgen_armor_piercing.json with the values of {@link PurgenArmorPiercing}.
 */
public class ModEnchantments {
    public static final ResourceKey<Enchantment> PURGEN_PIERCING =
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "purgen_armor_piercing"));
}
