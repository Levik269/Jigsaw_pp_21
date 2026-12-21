
package net.svisvi.jigsawpp.item.armor;
import net.svisvi.jigsawpp.client.extensions.ClientExtensionsProvider;

import net.svisvi.jigsawpp.init.ModDataComponents;
import net.minecraft.world.item.ArmorMaterial;
import net.svisvi.jigsawpp.item.init.ModArmorMaterials;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.entity.armor.ChickMaskModel;
import net.svisvi.jigsawpp.entity.armor.JotaroHatModel;
import net.svisvi.jigsawpp.entity.init.ModModelLayers;
import net.svisvi.jigsawpp.item.grenades.AbstractGrenadeItem;
import net.svisvi.jigsawpp.item.grenades.PonosGrenadeItem;
import net.svisvi.jigsawpp.item.init.ModItems;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class ChickMaskItem extends ArmorItem {
    public ChickMaskItem(Type type, Properties properties) {
        super(ModArmorMaterials.CHICK_MASK, type, ModArmorMaterials.durability(properties, getDurabilityForType(type)));
    }

    // 1.20.1: ArmorMaterial#getDurabilityForType; since 1.21 durability is set in Item.Properties
    public static int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{13, 15, 16, 11}[type.getSlot().getIndex()] * 5;
    }

    // 1.20.1: ArmorMaterial#getDefenseForType; used by ModArmorMaterials.CHICK_MASK
    public static int getDefenseForType(ArmorItem.Type type) {
        return new int[]{0, 0, 0, 1}[type.getSlot().getIndex()];
    }

    public static class Helmet extends ChickMaskItem implements ClientExtensionsProvider<IClientItemExtensions> {
        public Helmet() {
            super(Type.HELMET, new Properties());
        }

        @Override
        // 1.20.1 initializeClient (Forge); registered through RegisterClientExtensionsEvent since NeoForge 21
        public void registerClientExtensions(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(new IClientItemExtensions() {
                @Override
                public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
                    HumanoidModel armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
                            Map.of("head", new ChickMaskModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.CHICK_MASK_LAYER)).head, "hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "body",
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
            return ResourceLocation.parse("jigsaw_pp:textures/models/armor/chick.png");
        }

        @Override
        public void inventoryTick(ItemStack itemstack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
            super.inventoryTick(itemstack, pLevel, pEntity, pSlotId, pIsSelected);
            Level world = pEntity.level();
            if (!world.isClientSide()) {
                boolean enable = false;

                // ========== mask is on head? ==========
                boolean isWorn = false;
                if (pEntity instanceof LivingEntity living) {
                    ItemStack headStack = living.getItemBySlot(EquipmentSlot.HEAD);
                    if (headStack.getItem() == this) {
                        isWorn = true;
                    }
                }

                if (!isWorn) {
                    return;
                }
                // =========== niggaz

                if (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) < 120) {
                    itemstack.set(ModDataComponents.PENIS, (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) + 1));
                }

                if (!pEntity.isShiftKeyDown()) {
                    itemstack.set(ModDataComponents.SUS, (false));
                } else if (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) >= 30
                        && !itemstack.getOrDefault(ModDataComponents.SUS, false)
                        && pEntity.isShiftKeyDown() && (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) < 130)) {

                    itemstack.set(ModDataComponents.CHICK, (itemstack.getOrDefault(ModDataComponents.CHICK, 0.0D) + 1));
                    if (world instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.FLAME, pEntity.getX(), pEntity.getY(), pEntity.getZ(), 1, 0.1, 0.1, 0.1, 0.01);
                    }
                    if (pLevel.getRandom().nextFloat() >= 0.97) {
                        pLevel.playSound(null, pEntity.getOnPos(),
                                SoundEvents.CHICKEN_AMBIENT,
                                SoundSource.PLAYERS, 2, 1);
                    }
                    }
                }
            if ((itemstack.getOrDefault(ModDataComponents.CHICK, 0.0D) > 100) && pEntity.isShiftKeyDown()){

                    // Play sound only once (server will broadcast to clients)
                    Level level = (Level) world;
                    level.playSound(null, pEntity.getOnPos(),
                            SoundEvents.CHICKEN_EGG,
                            SoundSource.PLAYERS, 2, -1);
                    if (level instanceof ServerLevel serverLevel){
                        serverLevel.sendParticles(ParticleTypes.POOF, pEntity.getX(), pEntity.getY(), pEntity.getZ(), 100, 0.3, 1, 0.3, 0.01);
                        if (pLevel.getRandom().nextFloat() <= 0.93) {
                            ItemEntity entityToSpawn = new ItemEntity(serverLevel, pEntity.getX(), pEntity.getY(), pEntity.getZ(), new ItemStack(Items.EGG));
                            entityToSpawn.setPickUpDelay(20);
                            serverLevel.addFreshEntity(entityToSpawn);
                        } else {
                            Item grenadeItem = ModItems.PONOS_GRENADE.get();
                            if (grenadeItem instanceof AbstractGrenadeItem grenadeItemz) {
                                ThrowableItemProjectile grenade = grenadeItemz.setProjectile(pLevel, pEntity instanceof Player pla ? pla : (Player) null, itemstack);
                                grenade.setItem(new ItemStack(grenadeItem));
                                grenade.setOwner(pEntity);
                                grenade.shootFromRotation(pEntity, 90, pEntity.getYRot(), 0.0F, 0.5F, 0.1F);
                                pLevel.addFreshEntity(grenade);
                            }
                        }
                    }

                    itemstack.set(ModDataComponents.SUS, (true));
                    if (pEntity instanceof Player _player)
                        _player.getCooldowns().addCooldown(itemstack.getItem(), 60);
                    itemstack.set(ModDataComponents.PENIS, 0.0D);
                    itemstack.set(ModDataComponents.CHICK, 0.0D);
                }
            }
        }
    }