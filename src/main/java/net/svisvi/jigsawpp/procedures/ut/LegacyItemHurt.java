package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

/**
 * ItemStack#hurt(int, RandomSource, ServerPlayer) was removed in 1.20.5. The mod calls it with its own RandomSource
 * (often RandomSource.create()), then shrinks/resets the stack itself when it returns true.
 * This is the 1.20.1 method body, including its Unbreaking roll (DigDurabilityEnchantment#shouldIgnoreDurabilityDrop),
 * so durability changes exactly as before.
 */
public class LegacyItemHurt {

    public static boolean hurt(ItemStack stack, int amount, RandomSource random, @Nullable ServerPlayer user) {
        if (!stack.isDamageableItem()) {
            return false;
        } else {
            if (amount > 0) {
                int i = unbreakingLevel(stack);
                int j = 0;

                for (int k = 0; i > 0 && k < amount; ++k) {
                    if (shouldIgnoreDurabilityDrop(stack, i, random)) {
                        ++j;
                    }
                }

                amount -= j;
                if (amount <= 0) {
                    return false;
                }
            }

            if (user != null && amount != 0) {
                CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(user, stack, stack.getDamageValue() + amount);
            }

            int l = stack.getDamageValue() + amount;
            stack.setDamageValue(l);
            return l >= stack.getMaxDamage();
        }
    }

    // 1.20.1 DigDurabilityEnchantment#shouldIgnoreDurabilityDrop
    private static boolean shouldIgnoreDurabilityDrop(ItemStack stack, int level, RandomSource random) {
        if (stack.getItem() instanceof ArmorItem && random.nextFloat() < 0.6F) {
            return false;
        } else {
            return random.nextInt(level + 1) > 0;
        }
    }

    private static int unbreakingLevel(ItemStack stack) {
        ItemEnchantments enchantments = stack.getTagEnchantments();
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            if (holder.is(Enchantments.UNBREAKING)) {
                return enchantments.getLevel(holder);
            }
        }
        return 0;
    }
}
