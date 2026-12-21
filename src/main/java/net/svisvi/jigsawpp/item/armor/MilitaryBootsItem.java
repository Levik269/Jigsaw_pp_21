
package net.svisvi.jigsawpp.item.armor;

import net.minecraft.world.item.ArmorMaterial;
import net.svisvi.jigsawpp.item.init.ModArmorMaterials;

import com.google.common.collect.Iterables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.ArmorDyeRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.effect.init.ModEffects;
import net.svisvi.jigsawpp.entity.armor.JotaroHatModel;
import net.svisvi.jigsawpp.entity.init.ModModelLayers;
import net.svisvi.jigsawpp.procedures.Honk;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
public abstract class MilitaryBootsItem extends ArmorItem {
    public MilitaryBootsItem(Type type, Properties properties) {
        super(ModArmorMaterials.MILITARY_BOOTS, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{190, 15, 16, 11}[type.getSlot().getIndex()];
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.MILITARY_BOOTS
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{1, 0, 0, 1}[type.getSlot().getIndex()];
    }

    public static class Boots extends MilitaryBootsItem {
        public Boots() {
            super(Type.BOOTS, new Properties());
        }


        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
            list.add(Component.translatable("item.jigsaw_pp.military_boots.desc"));
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/military_boots.png");
        }















































































































































































        @Override
        public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                if (!entity.isShiftKeyDown()) {

                    player.addEffect(new MobEffectInstance(ModEffects.POOP_WALKING, 10, 0, (true), (false)));
            }
        }





    }                                                   }
}
