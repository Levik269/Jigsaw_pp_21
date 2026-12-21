package net.svisvi.jigsawpp.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.svisvi.jigsawpp.JigsawPpMod;

public class ModSounds {
        public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, JigsawPpMod.MODID);
        public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE = REGISTRY.register("whistle", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "whistle")));
        public static final DeferredHolder<SoundEvent, SoundEvent> MOSS_ELEPHANT_PROOT = REGISTRY.register("moss_elephant_proot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "moss_elephant_proot")));
        public static final DeferredHolder<SoundEvent, SoundEvent> MOSS_ELEPHANT_ANGRY_PROOT = REGISTRY.register("moss_elephant_angry_proot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "moss_elephant_angry_proot")));
        public static final DeferredHolder<SoundEvent, SoundEvent> FACTORY_HEATER = REGISTRY.register("factory_heater", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "factory_heater")));
        public static final DeferredHolder<SoundEvent, SoundEvent> ALPHA_BOMB = REGISTRY.register("alpha_bomb", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "alpha_bomb")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BLABBIT_LIVE_0 = REGISTRY.register("blabbit_live_0", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "blabbit_live_0")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BLABBIT_LIVE_1 = REGISTRY.register("blabbit_live_1", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "blabbit_live_1")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BLABBIT_LIVE_2 = REGISTRY.register("blabbit_live_2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "blabbit_live_2")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BLABBIT_LIVE_3 = REGISTRY.register("blabbit_live_3", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "blabbit_live_3")));
        public static final DeferredHolder<SoundEvent, SoundEvent> CLOWN_HORN = REGISTRY.register("clown_horn", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "clown_horn")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BEAVER_SPIDER_AMBIENT = REGISTRY.register("beaver_spider_ambient", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaver_spider_ambient")));
        public static final DeferredHolder<SoundEvent, SoundEvent> BEAVER_SPIDER_CHOP = REGISTRY.register("beaver_spider_chop", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaver_spider_chop")));  
        public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_BEAVER_AMBIENT_1 = REGISTRY.register("beaverzombie_ambient_1", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaverzombie_ambient_1")));
        public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_BEAVER_AMBIENT_2 = REGISTRY.register("beaverzombie_ambient_2", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaverzombie_ambient_2")));
        public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_BEAVER_AMBIENT_3 = REGISTRY.register("beaverzombie_ambient_3", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaverzombie_ambient_3")));
        public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_BEAVER_AMBIENT_4 = REGISTRY.register("beaverzombie_ambient_4", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaverzombie_ambient_4")));
        public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_BEAVER_AMBIENT_5 = REGISTRY.register("beaverzombie_ambient_5", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "beaverzombie_ambient_5")));
        public static final DeferredHolder<SoundEvent, SoundEvent> FART = REGISTRY.register("fart", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("jigsaw_pp", "fart")));
}
