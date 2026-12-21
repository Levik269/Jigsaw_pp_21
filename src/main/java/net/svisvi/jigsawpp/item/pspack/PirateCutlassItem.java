package net.svisvi.jigsawpp.item.pspack;

import net.svisvi.jigsawpp.procedures.ut.LegacyItemHurt;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PirateCutlassItem extends SwordItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 1200;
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
                return 24;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Blocks.SUNFLOWER));
            }
        };

    public PirateCutlassItem() {
        super(TIER, new Properties().attributes(SwordItem.createAttributes(TIER, 3, -1f)));
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
        InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        CutlassHotEventProcedure.execute(entity, ar.getObject());
        return ar;
    }
    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.translatable("item.jigsaw_pp.pirate_cutlass.desc"));
    }
    public class CutlassHotEventProcedure {
        public static void execute(Entity entity, ItemStack itemstack) {
            if (entity == null)
                return;
            double speed = 0;
            double Yaw = 0;
            speed = 0.8;
            Yaw = entity.getYRot();
            entity.setDeltaMovement(new Vec3((speed * Math.cos((Yaw + 90) * (Math.PI / 180))), (entity.getDeltaMovement().y()), (speed * Math.sin((Yaw + 90) * (Math.PI / 180)))));
            if (entity instanceof Player _player)
                _player.getCooldowns().addCooldown(itemstack.getItem(), 20);
            {
                ItemStack _ist = itemstack;
                if (LegacyItemHurt.hurt(_ist, 1, RandomSource.create(), null)) {
                    _ist.shrink(1);
                    _ist.setDamageValue(0);
                }
            }
        }
    }
}
