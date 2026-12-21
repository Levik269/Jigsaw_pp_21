
package net.svisvi.jigsawpp.item.armor;
import net.svisvi.jigsawpp.client.extensions.ClientExtensionsProvider;

import net.svisvi.jigsawpp.item.init.ModArmorMaterials;
import net.minecraft.world.item.Item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.entity.armor.SuicideVestModel;
import net.svisvi.jigsawpp.entity.init.ModModelLayers;
import net.svisvi.jigsawpp.procedures.ut.DristExplosion;
import net.svisvi.jigsawpp.procedures.radio.IRadioActivatable;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class SuicideVestItem extends ArmorItem implements IRadioActivatable {
    public SuicideVestItem(Type type, Properties properties) {
        super(ModArmorMaterials.SUICIDE_VEST, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{13, 15, 100, 11}[type.getSlot().getIndex()];
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.SUICIDE_VEST
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{0, 0, 1, 1}[type.getSlot().getIndex()];
    }

    @Override
    public void activate(@Nullable Level level, @Nullable BlockPos pos, @Nullable Entity entity, @Nullable Entity owner, @Nullable Entity activator, @Nullable ItemStack thisStack) {
        LivingEntity ownere = null;
        if (owner instanceof LivingEntity) {
            ownere = (LivingEntity) owner;
        }
        DristExplosion.harmfulDristExplode(level, pos, 5, Level.ExplosionInteraction.NONE, ownere);
        if (thisStack != null) {
            thisStack.shrink(1);
        }
        if (owner != null) {
            DamageSource damageSource = new DamageSource(owner.damageSources().explosion(activator, owner).typeHolder(), entity, activator);
            owner.hurt(damageSource, 32500);
        }

    }




    public static class Chestplate extends SuicideVestItem implements ClientExtensionsProvider<IClientItemExtensions> {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties());
        }

        @Override
        // 1.20.1 initializeClient (Forge); registered through RegisterClientExtensionsEvent since NeoForge 21
        public void registerClientExtensions(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(new IClientItemExtensions() {
                @Override
                public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
                    HumanoidModel armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
                            Map.of("body", new SuicideVestModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.SUICIDE_VEST_LAYER)).body, "hat",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "head",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_arm",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_arm",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_leg",
                                    new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_leg",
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
            list.add(Component.translatable("item.jigsaw_pp.suicide_vest.desc"));
        }

        @Override
        public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/suicide_vest.png");
        }

    }
}
