
package net.svisvi.jigsawpp.item.armor;

import net.svisvi.jigsawpp.item.init.ModArmorMaterials;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.svisvi.jigsawpp.procedures.ut.IPoopProtective;
import net.svisvi.jigsawpp.procedures.ut.PoopProtectionArmorConditions;

import java.util.List;

public abstract class HazmatItem extends ArmorItem implements IPoopProtective {
    public HazmatItem(ArmorItem.Type type, Item.Properties properties) {
        super(ModArmorMaterials.HAZMAT, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));

    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{13, 15, 16, 11}[type.getSlot().getIndex()] * 6;
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.HAZMAT
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{1, 2, 4, 2}[type.getSlot().getIndex()];
    }

    public void onGas(ItemStack itemStack, Entity entity){
        PoopProtectionArmorConditions.defaultAction(entity, itemStack, "gas");
    }
    public void onLiquid(ItemStack itemStack, Entity entity){
        PoopProtectionArmorConditions.defaultAction(entity, itemStack, "liquid");
    }

    public static class Helmet extends HazmatItem {
        public Helmet() {
            super(ArmorItem.Type.HELMET, new Item.Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/hazmat_layer_1.png");
        }
    }

    public static class Chestplate extends HazmatItem {
        public Chestplate() {
            super(ArmorItem.Type.CHESTPLATE, new Item.Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/hazmat_layer_1.png");
        }
    }

    public static class Leggings extends HazmatItem {
        public Leggings() {
            super(ArmorItem.Type.LEGGINGS, new Item.Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/hazmat_layer_2.png");
        }
    }

    public static class Boots extends HazmatItem {
        public Boots() {
            super(ArmorItem.Type.BOOTS, new Item.Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/hazmat_layer_1.png");
        }
    }
}
