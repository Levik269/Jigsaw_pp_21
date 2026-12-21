
package net.svisvi.jigsawpp.item.armor;

import net.minecraft.world.item.ArmorMaterial;
import net.svisvi.jigsawpp.item.init.ModArmorMaterials;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.entity.armor.JotaroHatModel;
import net.svisvi.jigsawpp.entity.init.ModModelLayers;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class UnderwearItem extends ArmorItem {
    public UnderwearItem(Type type, Properties properties) {
        super(ModArmorMaterials.UNDERWEAR, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{13, 250, 16, 11}[type.getSlot().getIndex()] * 5;
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.UNDERWEAR
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{0, 3, 0, 1}[type.getSlot().getIndex()];
    }

    public static class Leggings extends UnderwearItem {
        public Leggings() {
            super(ArmorItem.Type.LEGGINGS, new Item.Properties());
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/underwear.png");
        }
    }
}
