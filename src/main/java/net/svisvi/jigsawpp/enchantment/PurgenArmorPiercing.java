package net.svisvi.jigsawpp.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Since 1.21 {@link Enchantment} is a final record loaded from data packs, so this can no longer be a subclass.
 * The 1.20.1 definition is kept here and mirrored 1:1 in data/jigsaw_pp/enchantment/purgen_armor_piercing.json:
 * <ul>
 *     <li>Rarity.VERY_RARE &rarr; "weight": 1, "anvil_cost": 8 (vanilla value for very rare)</li>
 *     <li>EquipmentSlot.MAINHAND &rarr; "slots": ["mainhand"]</li>
 *     <li>getMaxLevel() = 1 &rarr; "max_level": 1</li>
 *     <li>getMinCost(level) = 10 + 30 * (level - 1) &rarr; "min_cost": {base 10, per_level_above_first 30}</li>
 *     <li>getMaxCost(level) = super.getMaxCost(level) + 50 = getMinCost(level) + 5 + 50 &rarr; "max_cost": {base 65, per_level_above_first 30}</li>
 *     <li>canEnchant(stack) = stack.getItem() instanceof PurgenGunItem &rarr; "supported_items": "#jigsaw_pp:enchantable/purgen_gun"</li>
 *     <li>not treasure, discoverable, tradeable &rarr; tag #minecraft:non_treasure</li>
 * </ul>
 */
public class PurgenArmorPiercing {
    public static final int MAX_LEVEL = 1;

    public static int getMinCost(int level) {
        return 10 + 30 * (level - 1); // Minimum XP cost
    }

    public static int getMaxCost(int level) {
        return getMinCost(level) + 5 + 50; // Maximum XP cost
    }

    /** Level of purgen_armor_piercing on the stack, read through the registry holder. */
    public static int getLevel(Level level, ItemStack stack) {
        return getLevel(level.registryAccess(), stack);
    }

    public static int getLevel(HolderLookup.Provider registries, ItemStack stack) {
        Optional<Holder.Reference<Enchantment>> holder = registries.lookupOrThrow(Registries.ENCHANTMENT).get(ModEnchantments.PURGEN_PIERCING);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }
}
