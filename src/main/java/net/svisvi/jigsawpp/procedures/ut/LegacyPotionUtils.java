package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The parts of 1.20.1 PotionUtils the mod used, on top of the minecraft:potion_contents component.
 * <ul>
 *     <li>getMobEffects: potion effects, then custom effects (as PotionUtils#getAllEffects)</li>
 *     <li>setCustomEffects: APPENDS to the existing custom list and does nothing for an empty collection,
 *     like PotionUtils#setCustomEffects did with "CustomPotionEffects"</li>
 * </ul>
 * 1.20.1 read the effects from NBT on every call, so callers always got fresh instances and could not
 * change the stack through them; the getters here copy for the same reason, and stored effects are copies too.
 */
public class LegacyPotionUtils {

    public static List<MobEffectInstance> getMobEffects(ItemStack stack) {
        List<MobEffectInstance> list = new ArrayList<>();
        stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()
                .forEach(effect -> list.add(new MobEffectInstance(effect)));
        return list;
    }

    public static List<MobEffectInstance> getCustomEffects(ItemStack stack) {
        List<MobEffectInstance> list = new ArrayList<>();
        for (MobEffectInstance effect : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).customEffects()) {
            list.add(new MobEffectInstance(effect));
        }
        return list;
    }

    public static ItemStack setCustomEffects(ItemStack stack, Collection<MobEffectInstance> effects) {
        if (!effects.isEmpty()) {
            PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            List<MobEffectInstance> list = new ArrayList<>(contents.customEffects());
            for (MobEffectInstance effect : effects) {
                list.add(new MobEffectInstance(effect));
            }
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(contents.potion(), contents.customColor(), list));
        }
        return stack;
    }
}
