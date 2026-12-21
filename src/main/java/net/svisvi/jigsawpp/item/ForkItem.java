package net.svisvi.jigsawpp.item;

import net.svisvi.jigsawpp.procedures.ut.LegacyItemHurt;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.svisvi.jigsawpp.procedures.ut.PonosClear;

import java.util.List;

public class ForkItem extends ShovelItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 4488;
            }

            public float getSpeed() {
                return 3f;
            }

            public float getAttackDamageBonus() {
                return 1f;
            }

            // 1.20.1: getLevel() = 2; Forge 1.20.1 treated an unsorted tier by vanilla level rules
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return BlockTags.INCORRECT_FOR_IRON_TOOL;
			}

            public int getEnchantmentValue() {
                return 2;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Items.IRON_INGOT));
            }
        };

    public ForkItem() {
        super(TIER, new Item.Properties().attributes(DiggerItem.createAttributes(TIER, 3, -2f)));
    }


    public void clear(ItemStack itemstack, LevelAccessor world, BlockPos pos){
        ItemStack _ist = itemstack;
        int a = PonosClear.clearPonosLiquid(world, pos.getX(), pos.getY(), pos.getZ(), 5);
        if (LegacyItemHurt.hurt(_ist, a, RandomSource.create(), null)) {
            _ist.shrink(1);
            _ist.setDamageValue(0);
        }

    }


    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
        InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        clear(entity.getItemInHand(hand), world, new BlockPos(entity.getBlockX(), entity.getBlockY(), entity.getBlockZ()));
        return ar;
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.translatable("item.jigsaw_pp.fork.desc"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        super.useOn(context);
        Player p = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        clear(p.getItemInHand(context.getHand()), context.getLevel(), pos);
        return InteractionResult.SUCCESS;
    }
}
