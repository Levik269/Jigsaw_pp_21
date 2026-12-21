package net.svisvi.jigsawpp.block.init;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.*;
import net.svisvi.jigsawpp.block.drist_tnt.DristTntBlock;
import net.svisvi.jigsawpp.block.drist_tnt.PooclearTntBlock;
import net.svisvi.jigsawpp.block.kega.KegaBlock;
import net.svisvi.jigsawpp.block.kega.KegaNullBlock;
import net.svisvi.jigsawpp.block.crops.Beaweed;
import net.svisvi.jigsawpp.block.factory_heater.FactoryHeaterBlock;
import net.svisvi.jigsawpp.block.lenin_bust.LeninBustBlock;
import net.svisvi.jigsawpp.block.purgen_factory.PurgenFactoryBlock;
import net.svisvi.jigsawpp.block.teapot.BlackTeapotBlock;

import net.svisvi.jigsawpp.block.PigTuffyak;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.svisvi.jigsawpp.block.teapot.FarFuhrerBlock;
import net.svisvi.jigsawpp.block.teapot.RawTeapotBlock;
import net.svisvi.jigsawpp.block.teapot.TeapotBlock;
import net.svisvi.jigsawpp.block.tntpot.NuclearTeapotBlock;
import net.svisvi.jigsawpp.block.tntpot.TntPotBlock;
import net.svisvi.jigsawpp.block.yoba.YobaBlock;
import net.svisvi.jigsawpp.block.yoba.YobaPoopBlock;
import net.svisvi.jigsawpp.fluid.fat.FatFluidBlock;
import net.svisvi.jigsawpp.fluid.ponos.PonosFluidBlock;


public class ModBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(JigsawPpMod.MODID);
    public static final DeferredBlock<Block> COAL_FOSSIL = REGISTRY.register("coal_fossil", () -> new CoalFossilBlock());
    public static final DeferredBlock<Block> FAT_BLOCK = REGISTRY.register("fat_block", () -> new FatBlock());
    public static final DeferredBlock<Block> PORK_BLOCK = REGISTRY.register("pork_block", () -> new PorkBlock());

    public static final DeferredBlock<LiquidBlock> PONOS_FLUID_BLOCK = REGISTRY.register("ponos_fluid_block",
            () -> new PonosFluidBlock());
    public static final DeferredBlock<LiquidBlock> FAT_FLUID_BLOCK = REGISTRY.register("fat_fluid_block",
            () -> new FatFluidBlock());
    public static final DeferredBlock<Block> RAW_TEAPOT = REGISTRY.register("raw_teapot", () -> new RawTeapotBlock());

    public static final DeferredBlock<Block> TEAPOT = REGISTRY.register("teapot", () -> new TeapotBlock());
    public static final DeferredBlock<Block> RANDOMPOT = REGISTRY.register("randompot", () -> new RandompotBlock());
    public static final DeferredBlock<Block> FARFUHRER = REGISTRY.register("farfuhrer", () -> new FarFuhrerBlock());
    public static final DeferredBlock<Block> BEAWEED_BLOCK = REGISTRY.register("beaweed_block", () -> new BeaweedBlock());
    public static final DeferredBlock<Block> BLACK_TEAPOT = REGISTRY.register("black_teapot", () -> new BlackTeapotBlock());
    public static final DeferredBlock<Block> FACTORY_HEATER = REGISTRY.register("factory_heater", () -> new FactoryHeaterBlock());
    public static final DeferredBlock<Block> PURGEN_FACTORY = REGISTRY.register("purgen_factory", () -> new PurgenFactoryBlock());
    public static final DeferredBlock<Block> BEAWEED = REGISTRY.register("beaweed",
            () -> new Beaweed(BlockBehaviour.Properties.ofLegacyCopy(Blocks.WHEAT).noOcclusion()
            ));
    public static final DeferredBlock<Block> KEGA = REGISTRY.register("kega", () -> new KegaBlock());
    public static final DeferredBlock<Block> KEGA_NULL = REGISTRY.register("kega_null", () -> new KegaNullBlock());
    public static final DeferredBlock<Block> YOBA = REGISTRY.register("yoba", () -> new YobaBlock());
    public static final DeferredBlock<Block> YOBA_POOP = REGISTRY.register("yoba_poop", () -> new YobaPoopBlock());
    public static final DeferredBlock<Block> POOPED_BRICKS = REGISTRY.register("pooped_bricks", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F)));
    public static final DeferredBlock<Block> LENIN_BUST = REGISTRY.register("lenin_bust", () -> new LeninBustBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASS).strength(0.6F).noOcclusion().sound(SoundType.STONE).ignitedByLava()));
    public static final DeferredBlock<Block> MOLD_BLOCK = REGISTRY.register("mold_block", () -> new MoldBlock());
    public static final DeferredBlock<Block> DIAMOND_IRON_BLOCK = REGISTRY.register("diamond_iron_block", () -> new DiamondIronBlock());
    public static final DeferredBlock<Block> BOTTLE_O_PRICEL = REGISTRY.register("bottle_o_pricel", () -> new BottleOPricelBlock());
    public static final DeferredBlock<Block> BEAVER_COMPUTER = REGISTRY.register("beaver_computer", () -> new BeaverComputerBlock());
    public static final DeferredBlock<Block> THRON = REGISTRY.register("thron", () -> new ThronBlock());
    public static final DeferredBlock<Block> PW_HAT = REGISTRY.register("pw_hat", () -> new PWHatBlock());
    public static final DeferredBlock<Block> BLABEGG = REGISTRY.register("blabegg", () -> new BlabeggBlock());
    public static final DeferredBlock<Block> DRIST_TNT = REGISTRY.register("drist_tnt", () -> new DristTntBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(SoundType.GRASS).ignitedByLava().isRedstoneConductor((bs, br, bp) -> false)));
    public static final DeferredBlock<Block> PLATE_EMPTY = REGISTRY.register("plate_empty", () -> new PlateEmptyBlock());
    public static final DeferredBlock<Block> PLATE_BREAD = REGISTRY.register("plate_bread", () -> new PlateBreadBlock());
    public static final DeferredBlock<Block> PIG_TUFFYAK = REGISTRY.register("pig_tuffyak", () -> new PigTuffyak());
    public static final DeferredBlock<Block> PSYCHO_STONE = REGISTRY.register("psycho_stone", () -> new PsychoStoneBlock());
    public static final DeferredBlock<Block> TNTPOT = REGISTRY.register("tntpot", () -> new TntPotBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(SoundType.STONE).strength(0.8f, 10f).ignitedByLava().isRedstoneConductor((bs, br, bp) -> false)));
    public static final DeferredBlock<Block> NUCLEAR_TEAPOT = REGISTRY.register("nuclear_teapot", () -> new NuclearTeapotBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(SoundType.STONE).strength(0.8f, 10f).ignitedByLava().isRedstoneConductor((bs, br, bp) -> false)));
    public static final DeferredBlock<Block> SHIT_BLOCK = REGISTRY.register("shit_block", () -> new ShitBlock());
    public static final DeferredBlock<Block> CREATIVE_HEAT_SOURCE = REGISTRY.register("creative_heat_source", () -> new CreativeHeatSourceBlock());
    public static final DeferredBlock<Block> POONAMI = REGISTRY.register("poonami", () -> new PoonamiBlock());
    public static final DeferredBlock<Block> POOCLEAR_TNT = REGISTRY.register("pooclear_tnt", () -> new PooclearTntBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).sound(SoundType.NETHERITE_BLOCK).strength(1.2f, 10f).ignitedByLava().isRedstoneConductor((bs, br, bp) -> false)));
    public static final DeferredBlock<Block> COPROLITE = REGISTRY.register("coprolite", () -> new CoproliteBlock());
    public static final DeferredBlock<Block> CHOCOLATE_BLOCK = REGISTRY.register("chocolate_block", () -> new ChocolateBlock());

}
