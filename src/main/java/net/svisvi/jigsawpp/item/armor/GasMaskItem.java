
package net.svisvi.jigsawpp.item.armor;
import net.svisvi.jigsawpp.client.extensions.ClientExtensionsProvider;

import net.svisvi.jigsawpp.item.init.ModArmorMaterials;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;
import net.svisvi.jigsawpp.entity.armor.GasMaskModel;
import net.svisvi.jigsawpp.entity.init.ModModelLayers;
import net.svisvi.jigsawpp.procedures.ut.IPoopProtective;
import net.svisvi.jigsawpp.procedures.ut.PoopProtectionArmorConditions;

import java.util.function.Consumer;
import java.util.Map;
import java.util.List;
import java.util.Collections;

public abstract class GasMaskItem extends ArmorItem implements IPoopProtective {
    public GasMaskItem(ArmorItem.Type type, Item.Properties properties) {
        super(ModArmorMaterials.GAS_MASK, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{13, 15, 16, 31}[type.getSlot().getIndex()] * 5;
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.GAS_MASK
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{0, 0, 0, 1}[type.getSlot().getIndex()];
    }

    public void onGas(ItemStack itemStack, Entity entity){
        PoopProtectionArmorConditions.defaultAction(entity, itemStack, "gas");
    }
    public void onLiquid(ItemStack itemStack, Entity entity){
        PoopProtectionArmorConditions.defaultAction(entity, itemStack, "liquid");
    }

    public static class Helmet extends GasMaskItem implements ClientExtensionsProvider<IClientItemExtensions>, IPoopProtective{
        public Helmet() {
            super(ArmorItem.Type.HELMET, new Item.Properties());
        }

        @Override
        // 1.20.1 initializeClient (Forge); registered through RegisterClientExtensionsEvent since NeoForge 21
        public void registerClientExtensions(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(new IClientItemExtensions() {
                @Override
                public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
                    HumanoidModel armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
                            Map.of("head", new GasMaskModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.GAS_MASK_LAYER)).head, "hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "body",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_arm",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_leg",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
                    armorModel.crouching = living.isShiftKeyDown();
                    armorModel.riding = defaultModel.riding;
                    armorModel.young = living.isBaby();
                    return armorModel;
                }
            });
        }

        @Override
        public void appendHoverText(ItemStack itemstack, Item.TooltipContext world, List<Component> list, TooltipFlag flag) {
            super.appendHoverText(itemstack, world, list, flag);
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/gas_mask.png");
        }


        @Override
        public void onLiquid(ItemStack itemStack, Entity entity) {

        }

        @Override
        public void onGas(ItemStack itemStack, Entity entity) {

        }
    }
}
