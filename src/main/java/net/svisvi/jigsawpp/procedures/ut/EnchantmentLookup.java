package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

/**
 * Enchantments are datapack registry entries since 1.21, so code holds ResourceKeys (Enchantments.BINDING_CURSE etc.)
 * and resolves holders through the level's registries when needed.
 */
public class EnchantmentLookup {
    /** 1.20.1 ItemStack#getEnchantmentLevel(Enchantment) for a key (0 when absent). */
    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> key) {
        ItemEnchantments enchantments = stack.getTagEnchantments();
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            if (holder.is(key)) {
                return enchantments.getLevel(holder);
            }
        }
        return 0;
    }

    public static Holder<Enchantment> holder(Level level, ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }
}
