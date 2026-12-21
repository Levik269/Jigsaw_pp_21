package net.svisvi.jigsawpp.item.pspack;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import com.google.common.collect.ImmutableList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;
import java.util.Random;

public class BrownCutlassItem extends SwordItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 1488;
            }

            public float getSpeed() {
                return 6f;
            }

            public float getAttackDamageBonus() {
                return 6f;
            }

            // 1.20.1: getLevel() = 2; Forge 1.20.1 treated an unsorted tier by vanilla level rules
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return BlockTags.INCORRECT_FOR_IRON_TOOL;
			}

            public int getEnchantmentValue() {
                return 2;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Items.ROSE_BUSH));
            }
        };

    public BrownCutlassItem() {
        super(TIER, new Properties().attributes(SwordItem.createAttributes(TIER, 6, -2.4f)));
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.translatable("item.jigsaw_pp.brown_cutlass.desc"));
    }

    @Override
    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
        boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
        //drainPoop(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity, sourceentity);
        List<MobEffect> all_effects = ImmutableList.copyOf(BuiltInRegistries.MOB_EFFECT.stream().toList());
        Random rand = new Random();
        MobEffect ef = all_effects.get(rand.nextInt(all_effects.size()));
        MobEffect bad_ef = all_effects.get(rand.nextInt(all_effects.size()));
        for(;!ef.isBeneficial();){
            ef = all_effects.get(rand.nextInt(all_effects.size()));
        }
        for(;bad_ef.isBeneficial();){
            bad_ef = all_effects.get(rand.nextInt(all_effects.size()));
        }
        entity.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(bad_ef), rand.nextInt(40, 200), rand.nextInt(2)));
        sourceentity.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ef), rand.nextInt(40, 200), rand.nextInt(2)));


        return retval;
    }
}
