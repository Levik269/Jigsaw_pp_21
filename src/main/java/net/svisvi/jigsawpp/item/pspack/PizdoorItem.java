package net.svisvi.jigsawpp.item.pspack;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

public class PizdoorItem extends SwordItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 80;
            }

            public float getSpeed() {
                return 4f;
            }

            public float getAttackDamageBonus() {
                return 8f;
            }

            // 1.20.1: getLevel() = 1; Forge 1.20.1 treated an unsorted tier by vanilla level rules
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return BlockTags.INCORRECT_FOR_STONE_TOOL;
			}

            public int getEnchantmentValue() {
                return 2;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Blocks.SPRUCE_DOOR));
            }
        };

    public PizdoorItem() {
        super(TIER, new Properties().attributes(SwordItem.createAttributes(TIER, 3, -3.2f)));
    }
}
