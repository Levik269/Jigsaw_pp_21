package net.svisvi.jigsawpp.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.PaintingVariant;

import net.svisvi.jigsawpp.JigsawPpMod;

/**
 * Painting variants are a datapack registry since 1.21: the variants themselves live in
 * data/jigsaw_pp/painting_variant/*.json (sizes there are in blocks, 1.20.1 code used pixels).
 * The keys below keep the old field names.
 */
public class ModPaintings {
    // 48x64 px -> data/jigsaw_pp/painting_variant/avebread.json (3x4 blocks)
    public static final ResourceKey<PaintingVariant> AVEBREAD = key("avebread");
    // 32x32 px -> data/jigsaw_pp/painting_variant/balls.json (2x2 blocks)
    public static final ResourceKey<PaintingVariant> BALLS = key("balls");
    // 64x32 px -> data/jigsaw_pp/painting_variant/beavernazi.json (4x2 blocks)
    public static final ResourceKey<PaintingVariant> BEAVERNAZI = key("beavernazi");
    // 48x48 px -> data/jigsaw_pp/painting_variant/blabbit.json (3x3 blocks)
    public static final ResourceKey<PaintingVariant> BLABBIT = key("blabbit");
    // 16x16 px -> data/jigsaw_pp/painting_variant/ded.json (1x1 blocks)
    public static final ResourceKey<PaintingVariant> DED = key("ded");
    // 16x16 px -> data/jigsaw_pp/painting_variant/dedsad.json (1x1 blocks)
    public static final ResourceKey<PaintingVariant> DEDSAD = key("dedsad");
    // 64x32 px -> data/jigsaw_pp/painting_variant/dristpunk2.json (4x2 blocks)
    public static final ResourceKey<PaintingVariant> DRISTPUNK2 = key("dristpunk2");
    // 64x48 px -> data/jigsaw_pp/painting_variant/pag.json (4x3 blocks)
    public static final ResourceKey<PaintingVariant> PAG = key("pag");
    // 64x48 px -> data/jigsaw_pp/painting_variant/pug.json (4x3 blocks)
    public static final ResourceKey<PaintingVariant> PUG = key("pug");
    // 64x48 px -> data/jigsaw_pp/painting_variant/potsight.json (4x3 blocks)
    public static final ResourceKey<PaintingVariant> POTSIGHT = key("potsight");
    // 32x32 px -> data/jigsaw_pp/painting_variant/slonik.json (2x2 blocks)
    public static final ResourceKey<PaintingVariant> SLONIK = key("slonik");
    // 64x48 px -> data/jigsaw_pp/painting_variant/svyatostrun.json (4x3 blocks)
    public static final ResourceKey<PaintingVariant> SVYATOSTRUN = key("svyatostrun");

    private static ResourceKey<PaintingVariant> key(String name) {
        return ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, name));
    }
}
