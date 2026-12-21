package net.svisvi.jigsawpp.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.entity.init.ModEntities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.svisvi.jigsawpp.procedures.ut.RegistriesGoon.getEntityRegistryName;

public class ModServerConfigs {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    // Config values with proper typing
    public static final ModConfigSpec.ConfigValue<String> JIGSAW;
    public static final ModConfigSpec.ConfigValue<Boolean> GIVE_PATCHOULI_BOOK;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EMPREGNATION_MOBS_LIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PURGEN_EFFECTS_BLACK_LIST;
    // Default values
    private static final List<String> DEFAULT_EMPREGNATION_MOBS = Arrays.asList(
            "jigsaw_pp:beaver_spider",
            "jigsaw_pp:stone_beaver",
            "jigsaw_pp:beaver",
            "minecraft:piglin",
            "minecraft:piglin_brute",
            "minecraft:zoglin",
            "minecraft:hoglin"
    );

    private static final List<String> DEFAULT_PURGEN_EFFECTS = Arrays.asList("jigsaw_pp:purgative");

    static {
        BUILDER.push("Configs for JIGSAW II mod");

        JIGSAW = BUILDER.comment("CHANGING THIS CAN CAUSE SERIOUS SHIT")
                .define("JIGSAW", "JIGSAW");

        EMPREGNATION_MOBS_LIST = BUILDER.comment("Mobs that can be empregnated")
                .defineList("EMPREGNATION_MOBS_LIST",
                        DEFAULT_EMPREGNATION_MOBS,
                        obj -> obj instanceof String
                );

        PURGEN_EFFECTS_BLACK_LIST = BUILDER.comment("Effects excluded from purgen randomization")
                .defineList("PURGEN_EFFECTS_BLACK_LIST",
                        DEFAULT_PURGEN_EFFECTS,
                        obj -> obj instanceof String
                );

        GIVE_PATCHOULI_BOOK = BUILDER.comment("Should player be given patchouli book on join")
                .define("GIVE_PATCHOULI_BOOK", Boolean.TRUE
                );

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    // Helper methods to get the lists safely
    public static List<String> getImpregnationMobs() {
        return new ArrayList<>(EMPREGNATION_MOBS_LIST.get());
    }

    public static List<String> getPurgenEffectsBlacklist() {
        return new ArrayList<>(PURGEN_EFFECTS_BLACK_LIST.get());
    }
}
