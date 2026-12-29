package net.svisvi.jigsawpp.item.pilule;

import net.svisvi.jigsawpp.init.ModDataComponents;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.svisvi.jigsawpp.procedures.ut.LegacyPotionUtils;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.svisvi.jigsawpp.effect.PurgativeEffect;
import net.svisvi.jigsawpp.effect.init.ModEffects;
import net.svisvi.jigsawpp.item.init.ModItems;
import net.svisvi.jigsawpp.procedures.ut.PiluleStyles;
import org.apache.commons.lang3.ObjectUtils;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

public class AbstractPiluleItem extends Item {
    static int duration = 1000;
    int duration_buff = 0;
    static int amplifier = 0;
    public static int EFFECTS_REVEAL = 50; //>= this value ---- effects are shown under pilule

    MobEffectInstance effect;


    public AbstractPiluleItem(MobEffectInstance _effect) {
        super(new Item.Properties().stacksTo(16).rarity(Rarity.COMMON)
                .food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0f).alwaysEdible()/* .meat(): since 1.20.5 -> item tag #minecraft:meat */
                        .effect(_effect, 1F)
                        .build()));
    }
//    public AbstractPiluleItem(MobEffectInstance effect, MobEffectInstance second_effect) {
//        super(new Item.Properties().stacksTo(16).rarity(Rarity.COMMON)
//                .food((new FoodProperties.Builder()).nutrition(0).saturationMod(0f).alwaysEat().meat()
//                        .effect(effect, 1F)
//                        .effect(second_effect, 1F)
//                        .build()));
//        secondary_effect = second_effect;
//    }

    @Override
    public int getUseDuration(ItemStack itemstack, LivingEntity entity) {
        return 16;
    }

    public static boolean doctorEnabled(Player player){;
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() == ModItems.DOCTOR_HELMET.get();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {

        Player player = Minecraft.getInstance().player;
        boolean isCreative = player != null && player.isCreative();

        //List<MobEffectInstance> efs = PotionUtils.getMobEffects(itemstack);

        list.add(Component.translatable("item.jigsaw_pp.pilule.duration"));
        list.add(Component.literal(Integer.toString(this.duration()/20))
                .append(Component.translatable("misc.jigsaw_pp.second"))
                .append(Component.literal("§7 + "))
                .append(Component.literal(Integer.toString(itemstack.getOrDefault(ModDataComponents.DURATION_BUFF, 0)/20)))
                .append(Component.translatable("misc.jigsaw_pp.second")));

        list.add(Component.translatable("item.jigsaw_pp.pilule.purity"));
        list.add(Component.literal(Integer.toString(purity(itemstack)))     .setStyle(PiluleStyles.purityLogic(purity(itemstack)))
                .append(Component.literal("%")));

        if (doctorEnabled(player)) {
            list.add(Component.translatable("item.jigsaw_pp.pilule.doctor_visibility"));
        }else if (isCreative){
            list.add(Component.translatable("item.jigsaw_pp.pilule.god_visibility"));
        }

        if (purity(itemstack) >= EFFECTS_REVEAL || isCreative || doctorEnabled(player)) {
            if (LegacyPotionUtils.getMobEffects(itemstack) != null) {
                list.add(Component.translatable("item.jigsaw_pp.pilule.sec_effect"));
                for (MobEffectInstance mobeffectinstance : LegacyPotionUtils.getMobEffects(itemstack)) {
                    list.add(Component.literal("§7")
                            .append(Component.translatable(mobeffectinstance.getDescriptionId())    .setStyle(PiluleStyles.effectLogic(mobeffectinstance)))
                            .append(Component.literal(" "))
                            .append(Component.literal(PiluleStyles.numberToRoman(mobeffectinstance.getAmplifier())    ).setStyle(PiluleStyles.effectLogic(mobeffectinstance)))
                            .append(Component.literal(" "))
                            .append(Integer.toString(mobeffectinstance.getDuration() / 20))
                            .append(Component.translatable("misc.jigsaw_pp.second")));
                }
                //list.add(Component.literal());
            }
        } else {
            list.add(Component.translatable("item.jigsaw_pp.pilule.sec_effect"));
            list.add(Component.translatable("item.jigsaw_pp.pilule.effects_hidden"));
        }


        super.appendHoverText(itemstack, world, list, flag);
    }

    public int duration(){return this.duration;}

    public int duration_buff(){
        return this.duration_buff;
    }
    public int amplifier(){return this.amplifier;}
    public MobEffectInstance effect(){return this.effect;}
    public int purity(ItemStack itemStack){return itemStack.getOrDefault(ModDataComponents.PURITY, 0);}

    public static void setDurationBuff(int durationBuff, ItemStack itemStack){
        itemStack.set(ModDataComponents.DURATION_BUFF, durationBuff);

    }
    public static void setPurity(int purity, ItemStack itemStack){
        itemStack.set(ModDataComponents.PURITY, purity);

    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {

        PurgativeEffect.addEffectInnerWay(entity, new MobEffectInstance(this.effect().getEffect(), this.duration()+itemstack.getOrDefault(ModDataComponents.DURATION_BUFF, 0), amplifier()));
        //probably do разводка for effects


        Player player = entity instanceof Player ? (Player)entity : null;
        if (player instanceof ServerPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayer)player, itemstack);
        }

        if (!world.isClientSide) {
            AbstractPiluleItem pilule = (AbstractPiluleItem) itemstack.getItem();
            if (pilule.purity(itemstack) >=85 ){
                curePotionEffects(entity);
            }
            for(MobEffectInstance mobeffectinstance : LegacyPotionUtils.getMobEffects(itemstack)) {
                if (mobeffectinstance.getEffect().value().isInstantenous()) {
                    if (mobeffectinstance.getEffect().is(ModEffects.BAD_EFFECT)){
                        mobeffectinstance.getEffect().value().applyInstantenousEffect(player, player, entity, mobeffectinstance.getAmplifier(), mobeffectinstance.getDuration());
                    } else {
                        mobeffectinstance.getEffect().value().applyInstantenousEffect(player, player, entity, mobeffectinstance.getAmplifier(), 1.0D);
                    }
                } else {
                    entity.addEffect(new MobEffectInstance(mobeffectinstance));
                }
            }
        }



        ItemStack retval = new ItemStack(ModItems.EMPTY_PILULE.get());
        super.finishUsingItem(itemstack, world, entity);
        if (itemstack.isEmpty()) {
            return retval;
        } else {
            if (entity instanceof Player _player && !_player.getAbilities().instabuild) {
                if (!_player.getInventory().add(retval))
                    _player.drop(retval, false);
            }
            return itemstack;
        }
    }

    public boolean curePotionEffects(LivingEntity entityLiving) { //But not purgative
        boolean ret = false;
        Iterator<MobEffectInstance> itr = entityLiving.getActiveEffectsMap().values().iterator();
        while (itr.hasNext()) {
            MobEffectInstance effect = itr.next();
//            if (MinecraftForge.EVENT_BUS.post(new PotionEvent.PotionRemoveEvent(entityLiving, effect))) {
//                continue;
//            }
            if (effect.getEffect().value().isBeneficial() == false && !effect.getEffect().is(ModEffects.PURGATIVE)) {
                //dont remove beneficial potions though such as speed, fire prot, night vision
                effect.getEffect().value().removeAttributeModifiers(entityLiving.getAttributes());
                itr.remove();
                ret = true;
                //entityLiving.effectsDirty = true;
                if (entityLiving instanceof Player) {
                    ((Player) entityLiving).getCooldowns().addCooldown(this, 30);
                }
            }
        }
        return ret;
    }

    public static boolean comparePilules(ItemStack first, ItemStack second){
        boolean logic = true;
        // getOrDefault returns Integer: compare values (1.20.1 compared int from getInt)
        if (first.getOrDefault(ModDataComponents.DURATION_BUFF, 0).intValue() != second.getOrDefault(ModDataComponents.DURATION_BUFF, 0).intValue()){
            logic = false;
            return logic;
        }
        if (first.getOrDefault(ModDataComponents.PURITY, 0).intValue() != second.getOrDefault(ModDataComponents.PURITY, 0).intValue()){
            logic = false;
            return logic;
        }
        if (!LegacyPotionUtils.getMobEffects(first).equals(LegacyPotionUtils.getMobEffects(second))){
            logic = false;
            return logic;
        }
        return logic;
    }

}
