package net.svisvi.jigsawpp.effect.init;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.effect.*;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS
            = DeferredRegister.create(Registries.MOB_EFFECT, JigsawPpMod.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> POOP = MOB_EFFECTS.register("poop",
            () -> new PoopEffect(MobEffectCategory.HARMFUL, -12372212));

    public static final DeferredHolder<MobEffect, MobEffect> PURGATIVE = MOB_EFFECTS.register("purgative",
            () -> new PurgativeEffect(MobEffectCategory.HARMFUL, -12372212));

    public static final DeferredHolder<MobEffect, MobEffect> RADIATION = MOB_EFFECTS.register("radiation",
            () -> new RadiationEffect(MobEffectCategory.HARMFUL, -10040320));


    public static final DeferredHolder<MobEffect, MobEffect> BAD_EFFECT = MOB_EFFECTS.register("random_bad_effect",
            () -> new RandomBadEffect(MobEffectCategory.HARMFUL));
    public static final DeferredHolder<MobEffect, MobEffect> GOOD_EFFECT = MOB_EFFECTS.register("random_good_effect",
            () -> new RandomBadEffect(MobEffectCategory.HARMFUL));
    public static final DeferredHolder<MobEffect, MobEffect> BVSOD = MOB_EFFECTS.register("bvsod",
            () -> new BeaverSODeffect());
    public static final DeferredHolder<MobEffect, MobEffect> EGGED = MOB_EFFECTS.register("egged",
            () -> new EggedEffect());
    public static final DeferredHolder<MobEffect, MobEffect> RECTAL_THRUST = MOB_EFFECTS.register("rectal_thrust",
            () -> new RectalThrustEffect(MobEffectCategory.HARMFUL, -12372212));
    public static final DeferredHolder<MobEffect, MobEffect> UNLEVITATION = MOB_EFFECTS.register("unlevitation",
            () -> new UnlevitationEffect(MobEffectCategory.HARMFUL, 6987972));
    public static final DeferredHolder<MobEffect, MobEffect> EMPREGNATION = MOB_EFFECTS.register("empregnation",
            () -> new EmpregnationEffect(MobEffectCategory.HARMFUL, 2037522));
    public static final DeferredHolder<MobEffect, MobEffect> PURGENMAN_BLESSING = MOB_EFFECTS.register("purgenman_blessing",
            () -> new PurgenManBlessingEffect(MobEffectCategory.HARMFUL, -12372212));
    public static final DeferredHolder<MobEffect, MobEffect> POOP_WALKING = MOB_EFFECTS.register("poop_walking",
            () -> new PoopWalkingEffect(MobEffectCategory.BENEFICIAL, -12372212));
    public static final DeferredHolder<MobEffect, MobEffect> METEORISM = MOB_EFFECTS.register("meteorism",
            () -> new MeteorismEffect(MobEffectCategory.BENEFICIAL, 6987972));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
