package net.svisvi.jigsawpp.item.pspack;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class ArmItem extends SwordItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 128;
            }

            public float getSpeed() {
                return 4f;
            }

            public float getAttackDamageBonus() {
                return -1f;
            }

            // 1.20.1: getLevel() = 1; Forge 1.20.1 treated an unsorted tier by vanilla level rules
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return BlockTags.INCORRECT_FOR_STONE_TOOL;
			}

            public int getEnchantmentValue() {
                return 84;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Items.LEATHER));
            }
        };

    public ArmItem() {
        super(TIER, new Item.Properties().attributes(SwordItem.createAttributes(TIER, 3, 1f)));
    }
}
