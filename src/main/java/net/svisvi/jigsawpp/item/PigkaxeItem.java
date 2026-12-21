package net.svisvi.jigsawpp.item;

import net.minecraft.core.component.DataComponents;
import net.svisvi.jigsawpp.procedures.ut.LegacyItemHurt;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.item.init.ModItems;

import java.util.List;

public class PigkaxeItem extends PickaxeItem {
    private static final Tier TIER = new Tier() {
            public int getUses() {
                return 200;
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
                return 2;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemStack(Items.PORKCHOP));
            }
        };

    public PigkaxeItem() {
        super(TIER, new Item.Properties().food((new FoodProperties.Builder()).nutrition(3)
                .saturationModifier(0.1f).alwaysEdible()/* .meat(): since 1.20.5 -> item tag #minecraft:meat */.build()).attributes(DiggerItem.createAttributes(TIER, 1, -3f)));
    }

    @Override
    public boolean mineBlock(ItemStack pStack, Level pLevel, BlockState pState, BlockPos pPos, LivingEntity pEntityLiving) {
        if (!pLevel.isClientSide()) {
            pLevel.playSound(null, pPos, SoundEvents.PIG_HURT, SoundSource.NEUTRAL, 1, 1);
        } else {
            pLevel.playLocalSound(pPos, SoundEvents.PIG_HURT, SoundSource.NEUTRAL, 1, 1, false);
        }
        if (pStack.getDamageValue() == pStack.getMaxDamage() - 1){
            if (pEntityLiving instanceof Player _player) {
                ItemStack _setstack = new ItemStack(Items.LIGHTNING_ROD);
                _setstack.setCount(1);
                ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
            }
        }
        return super.mineBlock(pStack, pLevel, pState, pPos, pEntityLiving);

    }

    @Override
    public int getUseDuration(ItemStack itemstack, LivingEntity entity) {
        return 32;
    }
    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) {
        this.stopUsing(pLivingEntity);
    }

    private void stopUsing(LivingEntity pUser) {
        pUser.playSound(SoundEvents.PLAYER_BURP, 1.0F, 1.0F);
    }
    @Override
    public UseAnim getUseAnimation(ItemStack itemstack) {
        return UseAnim.EAT;
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.translatable("item.jigsaw_pp.pigkaxe.desc"));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
        //super.finishUsingItem()
//        pLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), this.getEatingSound(pFood), SoundSource.NEUTRAL, 1.0F, 1.0F + (pLevel.random.nextFloat() - pLevel.random.nextFloat()) * 0.4F);
        if (!(entity instanceof Player) || !((Player)entity).getAbilities().instabuild) {
            if (LegacyItemHurt.hurt(itemstack, 5, RandomSource.create(), null)) {
                itemstack.shrink(1);
                itemstack.setDamageValue(0);
                if (entity instanceof Player _player) {
                    ItemStack _setstack = new ItemStack(Items.LIGHTNING_ROD);
                    _setstack.setCount(1);
                    ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                }
            }
        }

        entity.gameEvent(GameEvent.EAT);
            if (entity instanceof Player) {
                ((Player) entity).getCooldowns().addCooldown(this, 30);
                if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) + ModItems.PIGKAXE.get().components().get(DataComponents.FOOD).nutrition() <= 20) {
                    if (entity instanceof Player _player)
                        _player.getFoodData().setFoodLevel(((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) + ModItems.PIGKAXE.get().components().get(DataComponents.FOOD).nutrition()));
                }
            }



        this.stopUsing(entity);



        return itemstack;

    }
}
