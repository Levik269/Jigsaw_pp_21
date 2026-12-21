package net.svisvi.jigsawpp.item;

import net.svisvi.jigsawpp.init.ModDataComponents;
import net.svisvi.jigsawpp.procedures.ut.LegacyItemHurt;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;

public class BeaverKnifeItem extends SwordItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 128;
            }

            public float getSpeed() {
                return 6f;
            }

            public float getAttackDamageBonus() {
                return 2f;
            }

            // 1.20.1: getLevel() = 2; Forge 1.20.1 treated an unsorted tier by vanilla level rules
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return BlockTags.INCORRECT_FOR_IRON_TOOL;
			}

            public int getEnchantmentValue() {
                return 5;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.EMPTY;
            }
        };

    public BeaverKnifeItem() {
        super(TIER, new Item.Properties().attributes(SwordItem.createAttributes(TIER, 2, -2.2000000000000002f)));
    }

    @Override
    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
        boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
        {
            ItemStack _ist = itemstack;
            if (LegacyItemHurt.hurt(_ist, 1, entity.level().random, null)) {
                _ist.shrink(1);
                _ist.setDamageValue(0);
            }
        }
        if (Mth.nextInt(entity.level().random, 1, 2) == 1) {
            itemstack.set(ModDataComponents.CHANCE, (true));
            if (entity.level().isClientSide())
                Minecraft.getInstance().gameRenderer.displayItemActivation(itemstack);
        } else {
            itemstack.set(ModDataComponents.CHANCE, (false));
        }
        return retval;
    }
}
