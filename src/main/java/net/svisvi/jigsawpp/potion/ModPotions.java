package net.svisvi.jigsawpp.potion;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.effect.init.ModEffects;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS
            = DeferredRegister.create(Registries.POTION, JigsawPpMod.MODID);

    public static final DeferredHolder<Potion, Potion> RECTAL_THRUST_POTION = POTIONS.register("rectal_thrust_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.RECTAL_THRUST, 200, 0)));

    public static final DeferredHolder<Potion, Potion> POOP_POTION = POTIONS.register("poop_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.POOP, 200, 0)));

    public static final DeferredHolder<Potion, Potion> PURGATIVE_POTION = POTIONS.register("purgative_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.PURGATIVE, 200, 0)));

    public static final DeferredHolder<Potion, Potion> BVSOD_POTION = POTIONS.register("bvsod_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.BVSOD, 200, 0)));

    public static final DeferredHolder<Potion, Potion> EGGED_POTION = POTIONS.register("egged_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.EGGED, 200, 0)));

    public static final DeferredHolder<Potion, Potion> UNLEVITATION_POTION = POTIONS.register("unlevitation_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.UNLEVITATION, 200, 0)));

    public static final DeferredHolder<Potion, Potion> EMPREGNATION_POTION = POTIONS.register("empregnation_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.EMPREGNATION, 2000, 0)));

    public static final DeferredHolder<Potion, Potion> PURGENMAN_BLESSING_POTION = POTIONS.register("purgenman_blessing_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.PURGENMAN_BLESSING, 2000, 0)));

    public static final DeferredHolder<Potion, Potion> POOP_WALKING_POTION = POTIONS.register("poop_walking_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.POOP_WALKING, 8000, 0)));

    public static final DeferredHolder<Potion, Potion> METEORISM_POTION = POTIONS.register("meteorism_potion",
            () -> new Potion(new MobEffectInstance(ModEffects.METEORISM, 2000, 0)));


    public static void register(IEventBus eventBus) {
        POTIONS.register(eventBus);
    }
}
