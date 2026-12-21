package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.core.registries.BuiltInRegistries;

public class RegistriesGoon {

    //ENTITIES
    public static String getEntityRegistryName(EntityType<?> entityType) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        return key != null ? key.toString() : null; // Returns "modid:entity_name"
    }

    public static EntityType<?> getEntityFromRegistryName(String registryName) {
        ResourceLocation key = ResourceLocation.parse(registryName);
        EntityType<?> ret = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace("minecraft_pig"));
        final EntityType<?> rett = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace("minecraft_pig"));
        try {
            ret = BuiltInRegistries.ENTITY_TYPE.get(key);
            if (ret == null){
                return rett;
            }
        } catch (Exception e){
            return rett;
        }
        return ret;
    }
    //ITEMS
    public static String getItemRegistryName(Item item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        return key != null ? key.toString() : null; // Returns "modid:item_name"
    }

    public static Item getItemFromRegistryName(String registryName) {
        ResourceLocation key = ResourceLocation.parse(registryName);
        // Default fallback to minecraft:potato
        final Item fallbackItem = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("potato"));

        if (key == null) {
            return fallbackItem;
        }

        try {
            Item item = BuiltInRegistries.ITEM.get(key);
            return item != null ? item : fallbackItem;
        } catch (Exception e) {
            return fallbackItem;
        }
    }

    //effects
    public static String getEffectRegistryName(MobEffect effect) {
        ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        return key != null ? key.toString() : null; // Returns "modid:effect_name"
    }

    public static MobEffect getEffectFromRegistryName(String registryName) {
        ResourceLocation key = ResourceLocation.parse(registryName);
        // Default fallback to minecraft:nausea
        final MobEffect fallbackEffect = BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.withDefaultNamespace("nausea"));

        if (key == null) {
            return fallbackEffect;
        }

        try {
            MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(key);
            return effect != null ? effect : fallbackEffect;
        } catch (Exception e) {
            return fallbackEffect;
        }
    }

}


