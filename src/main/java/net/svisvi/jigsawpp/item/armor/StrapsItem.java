
package net.svisvi.jigsawpp.item.armor;

import net.svisvi.jigsawpp.item.init.ModArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

public abstract class StrapsItem extends ArmorItem {
    public StrapsItem(Type type, Properties properties) {
        super(ModArmorMaterials.STRAPS, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{7, 15, 11, 6}[type.getSlot().getIndex()] * 6;
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.STRAPS
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{0, 0, 1, 0}[type.getSlot().getIndex()];
    }


    public static class Chestplate extends StrapsItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/straps.png");
        }
    }

}
