
/*
 *    MCreator note: This file will be RAPED on each build.
 */
package net.svisvi.jigsawpp.item.init;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.entity.emitters.FartGasEmitterEntity;
import net.svisvi.jigsawpp.entity.emitters.PoopGasEmitterEntity;
import net.svisvi.jigsawpp.entity.init.ModEntities;
import net.svisvi.jigsawpp.entity.jetstream_chair.JetstreamChairItem;
import net.svisvi.jigsawpp.entity.projectile.granadeProjectiles.GassyGrenadeProjectile;
import net.svisvi.jigsawpp.entity.projectile.granadeProjectiles.PurgenGrenadeProjectile;
import net.svisvi.jigsawpp.entity.rocket.RocketItem;
import net.svisvi.jigsawpp.fluid.init.ModFluids;
import net.svisvi.jigsawpp.item.FriedBeaweedSeedsItem;
import net.svisvi.jigsawpp.item.*;

import net.svisvi.jigsawpp.JigsawPpMod;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;


import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.svisvi.jigsawpp.item.armor.*;
import net.svisvi.jigsawpp.item.beaver_bomb.BeaverBombItem;
import net.svisvi.jigsawpp.item.drist_tnt_stick.DristTntStickItem;
import net.svisvi.jigsawpp.item.extinguisher.ExtinguisherItem;

import net.svisvi.jigsawpp.item.grenades.*;

import net.svisvi.jigsawpp.item.gas_bottle.AbstractGasBottleItem;

import net.svisvi.jigsawpp.item.materials.FittingItem;
import net.svisvi.jigsawpp.item.materials.RadiationCatalystActivatedItem;
import net.svisvi.jigsawpp.item.materials.RadiationCatalystNonActivatedItem;
import net.svisvi.jigsawpp.item.pilule.*;
import net.svisvi.jigsawpp.item.plunger.PlungerItem;
import net.svisvi.jigsawpp.item.poops.PoopisItem;
import net.svisvi.jigsawpp.item.poops.PoopsItem;
import net.svisvi.jigsawpp.item.pspack.*;
import net.svisvi.jigsawpp.item.purgen_gun.PurgenGunItem;
import net.svisvi.jigsawpp.item.purgen_gun.PurgenMachineGunItem;
import net.svisvi.jigsawpp.item.purgen_recipe_helpers.AbstractPurgenRecipeHelperItem;
import net.svisvi.jigsawpp.item.shit_cup.ShitCupItem;
import net.svisvi.jigsawpp.item.slon_gun.SlonGunGreenItem;
import net.svisvi.jigsawpp.item.slon_gun.SlonGunItem;
import net.svisvi.jigsawpp.item.sweet_bread.SweetBreadItem;
import net.svisvi.jigsawpp.item.ut.RadiationItem;


public class ModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(JigsawPpMod.MODID);
	public static final DeferredItem<Item> ELEPHANT_PICKAXE = REGISTRY.register("elephant_pickaxe", () -> new ElephantPickaxeItem());
	public static final DeferredItem<Item> MOSS_ELEPHANT_PICKAXE = REGISTRY.register("moss_elephant_pickaxe", () -> new MossElephantPickaxeItem());
	public static final DeferredItem<Item> STRAWBERRY_ELEPHANT_PICKAXE = REGISTRY.register("strawberry_elephant_pickaxe", () -> new StrawberryElephantPickaxeItem());

	public static final DeferredItem<Item> COAL_FOSSIL = block(ModBlocks.COAL_FOSSIL);
	public static final DeferredItem<Item> FAT_BLOCK = block(ModBlocks.FAT_BLOCK);
	public static final DeferredItem<Item> PORK_BLOCK = block(ModBlocks.PORK_BLOCK);
	public static final DeferredItem<Item> RAW_TEAPOT = block(ModBlocks.RAW_TEAPOT);
	public static final DeferredItem<Item> TEAPOT = block(ModBlocks.TEAPOT);
	public static final DeferredItem<Item> BLACK_TEAPOT = block(ModBlocks.BLACK_TEAPOT);
	public static final DeferredItem<Item> YOBA = block(ModBlocks.YOBA);
	public static final DeferredItem<Item> YOBA_POOP = block(ModBlocks.YOBA_POOP);
	public static final DeferredItem<Item> POOPED_BRICKS = block(ModBlocks.POOPED_BRICKS);
	public static final DeferredItem<Item> LENIN_BUST = block(ModBlocks.LENIN_BUST);
	public static final DeferredItem<Item> MOLD_BLOCK = block(ModBlocks.MOLD_BLOCK);
	public static final DeferredItem<Item> BEAVER_COMPUTER = block(ModBlocks.BEAVER_COMPUTER);
	public static final DeferredItem<Item> THRON = block(ModBlocks.THRON);
	public static final DeferredItem<Item> PW_HAT = block(ModBlocks.PW_HAT);
	public static final DeferredItem<Item> PLATE_EMPTY = block(ModBlocks.PLATE_EMPTY);
	public static final DeferredItem<Item> PLATE_BREAD = block(ModBlocks.PLATE_BREAD);
	public static final DeferredItem<Item> BLABEGG = block(ModBlocks.BLABEGG);
	public static final DeferredItem<Item> PIG_TUFFYAK = block(ModBlocks.PIG_TUFFYAK);
	public static final DeferredItem<Item> PSYCHO_STONE = block(ModBlocks.PSYCHO_STONE);
	public static final DeferredItem<Item> SHIT_BLOCK = block(ModBlocks.SHIT_BLOCK);
	public static final DeferredItem<Item> COPROLITE = block(ModBlocks.COPROLITE);
	public static final DeferredItem<Item> CHOCOLATE_BLOCK = block(ModBlocks.CHOCOLATE_BLOCK);
	public static final DeferredItem<Item> CREATIVE_HEAT_SOURCE = block(ModBlocks.CREATIVE_HEAT_SOURCE);


	public static final DeferredItem<Item> ZOMBIE_BEAVER_SPAWN_EGG = REGISTRY.register("zombie_beaver_spawn_egg",
        () -> new DeferredSpawnEggItem(ModEntities.ZOMBIE_BEAVER, 0x114f02, 0xf21313,
                new Item.Properties()));

  public static final DeferredItem<Item> ZOMBIE_BEAVER_SPAWNER_SPAWN_EGG = REGISTRY.register("zombie_beaver_spawner_spawn_egg",
        () -> new DeferredSpawnEggItem(ModEntities.ZOMBIE_BEAVER_SPAWNER, 0x114f02, 0x7f3300,
                new Item.Properties()));
  public static final DeferredItem<Item> BEAVER_SPIDER_SPAWN_EGG = REGISTRY.register("beaver_spider_spawn_egg",
        () -> new DeferredSpawnEggItem(ModEntities.BEAVER_SPIDER, 0x451d02, 0x0d0703,
                new Item.Properties()));

	public static final DeferredItem<Item> SWEET_BREAD = REGISTRY.register("sweet_bread", () -> new SweetBreadItem());
    public static final DeferredItem<Item> TEAPOD_SPIDER_SPAWN_EGG = REGISTRY.register("teapod_spider_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TEAPOD_SPIDER, 0xcfb1a0, 0xc06c3e,
                    new Item.Properties()));
	public static final DeferredItem<Item> BLACK_TEAPOD_SPIDER_SPAWN_EGG = REGISTRY.register("black_teapod_spider_spawn_egg",
			() -> new DeferredSpawnEggItem(ModEntities.BLACK_TEAPOD_SPIDER, 0x241610, 0xc06c3e,
					new Item.Properties()));
	public static final DeferredItem<Item> RAW_TEAPOD_SPIDER_SPAWN_EGG = REGISTRY.register("raw_teapod_spider_spawn_egg",
			() -> new DeferredSpawnEggItem(ModEntities.RAW_TEAPOD_SPIDER, 0xadb7d3, 0xc06c3e,
					new Item.Properties()));
	public static final DeferredItem<Item> MOSS_ELEPHANT_SPAWN_EGG = REGISTRY.register("moss_elephant_spawn_egg",
			() -> new DeferredSpawnEggItem(ModEntities.MOSS_ELEPHANT, 0x213818, 0x509e31,
					new Item.Properties()));
	public static final DeferredItem<Item> STONE_BEAVER_SPAWN_EGG = REGISTRY.register("stone_beaver_spawn_egg",
			() -> new DeferredSpawnEggItem(ModEntities.STONE_BEAVER, 0x482911, 0x1910e0,
					new Item.Properties()));
	public static final DeferredItem<Item> MOSS_ELEPHANT_THUMB = REGISTRY.register("moss_elephant_thumb", () -> new MossElephantThumbItem());

	public static final DeferredItem<Item> HAZMAT_HELMET = REGISTRY.register("hazmat_helmet", () -> new HazmatItem.Helmet());
	public static final DeferredItem<Item> HAZMAT_CHESTPLATE = REGISTRY.register("hazmat_chestplate", () -> new HazmatItem.Chestplate());
	public static final DeferredItem<Item> HAZMAT_LEGGINGS = REGISTRY.register("hazmat_leggings", () -> new HazmatItem.Leggings());
	public static final DeferredItem<Item> HAZMAT_BOOTS = REGISTRY.register("hazmat_boots", () -> new HazmatItem.Boots());

	public static final DeferredItem<Item> BEAVER_HELMET = REGISTRY.register("beaver_helmet", () -> new BeaverItem.Helmet());
	public static final DeferredItem<Item> BEAVER_CHESTPLATE = REGISTRY.register("beaver_chestplate", () -> new BeaverItem.Chestplate());
	public static final DeferredItem<Item> BEAVER_BOOTS = REGISTRY.register("beaver_boots", () -> new BeaverItem.Boots());

	public static final DeferredItem<Item> GAS_MASK_HELMET = REGISTRY.register("gas_mask_helmet", () -> new GasMaskItem.Helmet());
	public static final DeferredItem<Item> JOTARO_HAT = REGISTRY.register("jotaro_hat", () -> new JotaroHatItem.Helmet());
	public static final DeferredItem<Item> CHICK_MASK = REGISTRY.register("chick_mask", () -> new ChickMaskItem.Helmet());
	public static final DeferredItem<Item> STRAPS = REGISTRY.register("straps", () -> new StrapsItem.Chestplate());
	public static final DeferredItem<Item> DOCTOR_HELMET = REGISTRY.register("doctor_helmet", () -> new DoctorHelmetItem.Helmet());


	public static final DeferredItem<Item> SLON_GUN = REGISTRY.register("slon_gun", () -> new SlonGunItem());

	public static final DeferredItem<Item> SLAVE_HELMET = REGISTRY.register("slave_helmet", () -> new SlaveItem.Helmet());
	public static final DeferredItem<Item> SLAVE_CHESTPLATE = REGISTRY.register("slave_chestplate", () -> new SlaveItem.Chestplate());
	public static final DeferredItem<Item> SLAVE_LEGGINGS = REGISTRY.register("slave_leggings", () -> new SlaveItem.Leggings());
	public static final DeferredItem<Item> SLAVE_BOOTS = REGISTRY.register("slave_boots", () -> new SlaveItem.Boots());

	public static final DeferredItem<Item> DRIST_BUTTON = REGISTRY.register("drist_button", () -> new DristButtonItem());

	public static final DeferredItem<Item> BEAWEED_SEEDS = REGISTRY.register("beaweed_seeds", () -> new ItemNameBlockItem(ModBlocks.BEAWEED.get(), new Item.Properties()));
	public static final DeferredItem<Item> FORK = REGISTRY.register("fork", () -> new ForkItem());
	public static final DeferredItem<Item> PONOS_BUCKET =REGISTRY.register(
			"ponos_bucket", () -> new BucketItem(ModFluids.PONOS.get(),
					new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	public static final DeferredItem<Item> FAT_BUCKET =REGISTRY.register(
			"fat_bucket", () -> new BucketItem(ModFluids.FAT.get(),
					new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	public static final DeferredItem<Item> SHIT_CUP =REGISTRY.register(
			"shit_cup", () -> new ShitCupItem(ModFluids.PONOS, new Item.Properties().stacksTo(1)));

	public static final DeferredItem<Item> EMPTY_PILULE = REGISTRY.register("empty_pilule", () -> new EmptyPiluleItem());
	public static final DeferredItem<Item> BASIC_PURGEN_PILULE = REGISTRY.register("basic_purgen_pilule", () -> new BasicPurgenPiluleItem());
	public static final DeferredItem<Item> ADVANCED_PURGEN_PILULE = REGISTRY.register("advanced_purgen_pilule", () -> new AdvancedPurgenPiluleItem());
	public static final DeferredItem<Item> CRYSTAL_PURGEN_PILULE = REGISTRY.register("crystal_purgen_pilule", () -> new CrystalPurgenPiluleItem());

	public static final DeferredItem<Item> EXTINGUISHER = REGISTRY.register("extinguisher", () -> new ExtinguisherItem());

	public static final DeferredItem<Item> PURGEN_BUNDLE = REGISTRY.register("purgen_bundle", () -> new PurgenBundleItem());

	public static final DeferredItem<Item> PURGEN_GUN = REGISTRY.register("purgen_gun", () -> new PurgenGunItem());
	public static final DeferredItem<Item> PURGEN_MACHINE_GUN = REGISTRY.register("purgen_machine_gun", () -> new PurgenMachineGunItem());

	public static final DeferredItem<Item> BEAWEED_SOUP = REGISTRY.register("beaweed_soup", () -> new BeaweedSoupItem());
	public static final DeferredItem<Item> SAWDUST_SOUP = REGISTRY.register("sawdust_soup", () -> new SawdustSoupItem());
	public static final DeferredItem<Item> BEAWEED_SCUM = REGISTRY.register("beaweed_scum", () -> new BeaweedScumItem());
	public static final DeferredItem<Item> BEAWEED_DUST = REGISTRY.register("beaweed_dust", () -> new BeaweedDustItem());
	public static final DeferredItem<Item> NUTCRACKER = REGISTRY.register("nutcracker", () -> new NutcrackerItem());

	public static final DeferredItem<Item> FRIED_BEAWEED_SEEDS = REGISTRY.register("fried_beaweed_seeds", () -> new FriedBeaweedSeedsItem());
	public static final DeferredItem<Item> BEAWEED_NUT = REGISTRY.register("beaweed_nut", () -> new BeaweedNutItem());

	public static final DeferredItem<Item> BEAWEED_BLOCK = block(ModBlocks.BEAWEED_BLOCK);
	public static final DeferredItem<Item> FACTORY_HEATER = block(ModBlocks.FACTORY_HEATER);
	public static final DeferredItem<Item> FARFUHRER = block(ModBlocks.FARFUHRER);
	public static final DeferredItem<Item> RANDOMPOT = block(ModBlocks.RANDOMPOT);
	public static final DeferredItem<Item> TNTPOT = block(ModBlocks.TNTPOT);
	public static final DeferredItem<Item> NUCLEAR_TEAPOT = block(ModBlocks.NUCLEAR_TEAPOT);


	// #################################################################
	// #################################################################
	// Kega components
	public static final DeferredItem<Item> NUCLEAR_PURGEN_PILULE = REGISTRY.register("nuclear_purgen_pilule", () -> new NuclearPurgenPiluleItem());
	public static final DeferredItem<Item> FITTING = REGISTRY.register("fitting", () -> new FittingItem());
	public static final DeferredItem<Item> PURGEN_FACTORY = block(ModBlocks.PURGEN_FACTORY);
	public static final DeferredItem<Item> PURGEN_FACTORY_BIG_THUMB = REGISTRY.register("purgen_factory_big_thumb", () -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> KEGA = block(ModBlocks.KEGA);
	public static final DeferredItem<Item> KEGA_NULL = block(ModBlocks.KEGA_NULL);
	public static final DeferredItem<Item> RADIATION_CATALYST_NON_ACTIVATED = REGISTRY.register("radiation_catalyst_non_activated", () -> new RadiationCatalystNonActivatedItem());
	public static final DeferredItem<Item> RADIATION_CATALYST_ACTIVATED = REGISTRY.register("radiation_catalyst_activated", () -> new RadiationCatalystActivatedItem());
	// #################################################################
	// #################################################################
	public static final DeferredItem<Item> MARMOSET = REGISTRY.register("marmoset", () -> new MarmosetItem());

	public static final DeferredItem<Item> GAY = REGISTRY.register("gay", () -> new RadiationItem(new Item.Properties().stacksTo(14), 0.001F));
	public static final DeferredItem<Item> BIG_NUCLEAR_TEAPOT = REGISTRY.register("big_nuclear_teapot", () -> new AbstractPurgenRecipeHelperItem());
	public static final DeferredItem<Item> BIG_TEAPOT = REGISTRY.register("big_teapot", () -> new AbstractPurgenRecipeHelperItem());
	public static final DeferredItem<Item> PURGEN_RECIPE_HELPER_CLOCK = REGISTRY.register("prh_clock", () -> new AbstractPurgenRecipeHelperItem());
	public static final DeferredItem<Item> PURGEN_RECIPE_HELPER_PURITY = REGISTRY.register("prh_purity", () -> new AbstractPurgenRecipeHelperItem());
	public static final DeferredItem<Item> PURGEN_RECIPE_HELPER_TNT = REGISTRY.register("prh_tnt", () -> new AbstractPurgenRecipeHelperItem());
	public static final DeferredItem<Item> BATCH_SIZE_CARD = REGISTRY.register("batch_size_card", () -> new BatchSizeCardItem());
	public static final DeferredItem<Item> BLABBIT_SPAWN_EGG = REGISTRY.register("blabbit_spawn_egg",
			() -> new DeferredSpawnEggItem(ModEntities.BLABBIT, 0xf3f6f4, 0x8e7cc3,
					new Item.Properties()));
	public static final DeferredItem<Item> BEAWEED_PLATE = REGISTRY.register("beaweed_plate", () -> new Item(new Item.Properties().stacksTo(64)));
	public static final DeferredItem<Item> SMART_BEAWEED_PLATE = REGISTRY.register("smart_beaweed_plate", () -> new Item(new Item.Properties().stacksTo(64)));
	public static final DeferredItem<Item> CARROT_COIL = REGISTRY.register("carrot_coil", () -> new Item(new Item.Properties().stacksTo(64)));
	public static final DeferredItem<Item> BLABBALL = REGISTRY.register("blabball", () -> new BlabballItem());
	public static final DeferredItem<Item> USELESS_PIE = REGISTRY.register("useless_pie", () -> new UselessPieItem());

	public static final DeferredItem<Item> SLONGUN_COSTIL =REGISTRY.register("slongun_costil", () -> new Item(new Item.Properties().stacksTo(64)));
	public static final DeferredItem<Item> SLONGUN_GREEN = REGISTRY.register("slon_gun_green", () -> new SlonGunGreenItem());
	public static final DeferredItem<Item> MOLD = REGISTRY.register("mold", () -> new MoldItem());
	public static final DeferredItem<Item> BEAVER_KNIFE = REGISTRY.register("beaver_knife", () -> new BeaverKnifeItem());
	public static final DeferredItem<Item> BEAVER_AXE = REGISTRY.register("beaver_axe", () -> new BeaverAxeItem());
	public static final DeferredItem<Item> SAPPER_SHOVEL = REGISTRY.register("sapper_shovel", () -> new SapperShovelItem());
	public static final DeferredItem<Item> PIGKAXE = REGISTRY.register("pigkaxe", () -> new PigkaxeItem());
	public static final DeferredItem<Item> POO_PICKAXE = REGISTRY.register("poo_pickaxe", () -> new PooPickaxeItem());
	public static final DeferredItem<Item> TUBE_19 = REGISTRY.register("tube_19", () -> new Tube19Item());
	public static final DeferredItem<Item> EGGS = REGISTRY.register("eggs", () -> new EggsItem());
	public static final DeferredItem<Item> TOTEM_OF_SHIT = REGISTRY.register("totem_of_shit", () -> new TotemOfShitItem());
	public static final DeferredItem<Item> POOPED_BREAD = REGISTRY.register("pooped_bread", () -> new PoopedBreadItem());
	public static final DeferredItem<Item> BEAVER_BOMB = REGISTRY.register("beaver_bomb", () -> new BeaverBombItem());
	public static final DeferredItem<Item> BEAVER_AMMO = REGISTRY.register("beaver_ammo", () -> new Item(new Item.Properties().stacksTo(64)));
	public static final DeferredItem<Item> BEAVERZOOKA = REGISTRY.register("beaverzooka", () -> new BeaverzookaItem());
	public static final DeferredItem<Item> ADMIN_STICK = REGISTRY.register("admin_stick", () -> new AdminStickItem());
	public static final DeferredItem<Item> TREE_LAUNCHER = REGISTRY.register("tree_launcher", () -> new TreeLauncherItem());

	//pspack

	public static final DeferredItem<Item> DIAMOND_IRON_INGOT = REGISTRY.register("diamond_iron_ingot", () -> new DiamondIronIngotItem());
	public static final DeferredItem<Item> ARM = REGISTRY.register("arm", () -> new ArmItem());
	public static final DeferredItem<Item> BEAVER_STAFF = REGISTRY.register("beaver_staff", () -> new BeaverStaffItem(new Tier() {
		public int getUses() {
			return 100;
		}

		public float getSpeed() {
			return 4f;
		}

		public float getAttackDamageBonus() {
			return 0f;
		}

		// 1.20.1: getLevel() = 1; Forge 1.20.1 treated an unsorted tier by vanilla level rules
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return BlockTags.INCORRECT_FOR_STONE_TOOL;
		}

		public int getEnchantmentValue() {
			return 2;
		}

		public Ingredient getRepairIngredient() {
			return Ingredient.of(new ItemStack(Items.STICK));
		}
	}));
	public static final DeferredItem<Item> BEAVER_STAFF_HONEY = REGISTRY.register("beaver_staff_honey", () -> new BeaverStaffHoneyItem());
	public static final DeferredItem<Item> BROWN_CUTLASS = REGISTRY.register("brown_cutlass", () -> new BrownCutlassItem());
	public static final DeferredItem<Item> CROSS = REGISTRY.register("cross", () -> new CrossItem());
	public static final DeferredItem<Item> LADLE = REGISTRY.register("ladle", () -> new LadleItem());
	public static final DeferredItem<Item> EMPTY_BOTTLE = REGISTRY.register("empty_bottle", () -> new EmptyBottleItem());
	public static final DeferredItem<Item> ROSE_BOTTLE = REGISTRY.register("rose_bottle", () -> new RoseBottleItem());
	public static final DeferredItem<Item> ERSHIK = REGISTRY.register("ershik", () -> new ErshikItem());
	public static final DeferredItem<Item> PADDLE = REGISTRY.register("paddle", () -> new PaddleItem());
	public static final DeferredItem<Item> PIRATE_CUTLASS = REGISTRY.register("pirate_cutlass", () -> new PirateCutlassItem());
	public static final DeferredItem<Item> PIZDOOR = REGISTRY.register("pizdoor", () -> new PizdoorItem());
	public static final DeferredItem<Item> PONOS_CUTLASS = REGISTRY.register("ponos_cutlass", () -> new PonosCutlassItem());
	public static final DeferredItem<Item> PRICEL_RAPIER = REGISTRY.register("pricel_rapier", () -> new PricelRapierItem());
	public static final DeferredItem<Item> ROAD_SIGN = REGISTRY.register("road_sign", () -> new RoadSignItem());
	public static final DeferredItem<Item> SHISHKIN = REGISTRY.register("shishkin", () -> new ShishkinItem());
	public static final DeferredItem<Item> SHIT_STICK = REGISTRY.register("shit_stick", () -> new ShitStickItem());
	public static final DeferredItem<Item> SKEWER = REGISTRY.register("skewer", () -> new SkewerItem());
	public static final DeferredItem<Item> BEAWEED_CHECKER = REGISTRY.register("beaweed_checker", () -> new BeaweedCheckerItem());
	public static final DeferredItem<Item> POMATO = REGISTRY.register("pomato", () -> new PomatoItem());
	public static final DeferredItem<Item> RADIO_HAT = REGISTRY.register("radio_hat", () -> new RadioHatItem());
	public static final DeferredItem<Item> HALF_HEART_OF_THE_SEA = REGISTRY.register("half_heart_of_the_sea", () -> new HalfHeartOfTheSeaItem());
	public static final DeferredItem<Item> DELLIST = REGISTRY.register("dellist", () -> new DellistItem());
	public static final DeferredItem<Item> FRIENDSHIP_FAN = REGISTRY.register("friendship_fan", () -> new FriendshipFanItem());
	public static final DeferredItem<Item> BOTTLE_O_PRICEL = block(ModBlocks.BOTTLE_O_PRICEL);
	public static final DeferredItem<Item> DIAMOND_IRON_BLOCK = block(ModBlocks.DIAMOND_IRON_BLOCK);
	public static final DeferredItem<Item> PLUNGER = REGISTRY.register("plunger", () -> new PlungerItem((new Item.Properties()).durability(250)));
	public static final DeferredItem<Item> DRIST_TNT = block(ModBlocks.DRIST_TNT);
	public static final DeferredItem<Item> POOCLEAR_TNT = block(ModBlocks.POOCLEAR_TNT);
	public static final DeferredItem<Item> DRIST_TNT_STICK = REGISTRY.register("drist_tnt_stick", () -> new DristTntStickItem());
	public static final DeferredItem<Item> JETSTREAM_CHAIR = REGISTRY.register("jetstream_chair", () -> new JetstreamChairItem(new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> HOT_FAT = REGISTRY.register("hot_fat", () -> new HotFatItem(new Item.Properties().stacksTo(16), 0.9f));
	public static final DeferredItem<Item> TALLOW = REGISTRY.register("tallow", () -> new TallowItem());
	public static final DeferredItem<Item> POOPS = REGISTRY.register("poops", () -> new PoopsItem());
	public static final DeferredItem<Item> POOPIS = REGISTRY.register("poopis", () -> new PoopisItem());
	public static final DeferredItem<Item> TEAPOT_DRILL = REGISTRY.register("teapot_drill", () -> new TeapotDrillItem());
	public static final DeferredItem<Item> TEAPOT_HAMMER = REGISTRY.register("teapot_hammer", () -> new TeapotHammerItem());
	public static final DeferredItem<Item> TEAPOT_RIFLE = REGISTRY.register("teapot_rifle", () -> new TeapotRiffleItem());
	public static final DeferredItem<Item> TEAPOT_LAUNCHER = REGISTRY.register("teapot_launcher", () -> new TeapotLauncherItem());
	public static final DeferredItem<Item> TEAPOT_CANNON = REGISTRY.register("teapot_cannon", () -> new TeapotCannonItem());
	public static final DeferredItem<Item> GRUEL = REGISTRY.register("gruel", () -> new GruelItem());
  public static final DeferredItem<Item> PURGEN_GRENADE = REGISTRY.register("purgen_smoke_grenade", () -> new PurgenGrenadeItem());
  public static final DeferredItem<Item> PURGEN_GRENADE_USED = REGISTRY.register("purgen_smoke_grenade_empty", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON))); 
  public static final DeferredItem<Item> PONOS_GRENADE = REGISTRY.register("ponos_smoke_grenade", () -> new PonosGrenadeItem());
  public static final DeferredItem<Item> PONOS_GRENADE_USED = REGISTRY.register("ponos_smoke_grenade_empty", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON))); 
  public static final DeferredItem<Item> GASSY_GRENADE = REGISTRY.register("gassy_smoke_grenade", () -> new GassyGrenadeItem());
  public static final DeferredItem<Item> GASSY_GRENADE_USED = REGISTRY.register("gassy_smoke_grenade_empty", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON))); 
	public static final DeferredItem<Item> FRIED_SOUP = REGISTRY.register("fried_soup", () -> new FriedSoupItem());
	public static final DeferredItem<Item> POONAMI = block(ModBlocks.POONAMI);
	public static final DeferredItem<Item> CURSED_COW_SPAWN_EGG = REGISTRY.register("cursed_cow_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CURSED_COW, 0x3f3223, 0x808080, new Item.Properties()));
	public static final DeferredItem<Item> TEETH = REGISTRY.register("teeth", () -> new TeethItem.Helmet());
	public static final DeferredItem<Item> SUICIDE_VEST = REGISTRY.register("suicide_vest", () -> new SuicideVestItem.Chestplate());
	public static final DeferredItem<Item> ONION = REGISTRY.register("onion", () -> new OnionItem.Helmet());
	public static final DeferredItem<Item> MERCHANT_MASK= REGISTRY.register("merchant_mask", () -> new MerchantMaskItem.Helmet());
	public static final DeferredItem<Item> JUNK = REGISTRY.register("junk", () -> new JunkItem.Chestplate());
	public static final DeferredItem<Item> JOKER_NOSE  = REGISTRY.register("joker_nose", () -> new JokerNoseItem.Helmet());
	public static final DeferredItem<Item> HITLER_NOSE = REGISTRY.register("hitler_nose", () -> new HitlerNoseItem.Helmet());
	public static final DeferredItem<Item> CLOWN_NOSE = REGISTRY.register("clown_nose", () -> new ClownNoseItem.Helmet());
	public static final DeferredItem<Item> BELLY = REGISTRY.register("belly", () -> new BellyItem.Chestplate());
	public static final DeferredItem<Item> BELLYJUNK = REGISTRY.register("bellyjunk", () -> new BellyJunkItem.Chestplate());
	public static final DeferredItem<Item> ALCOSHIRT = REGISTRY.register("alcoshirt", () -> new AlcoshirtItem.Chestplate());
	public static final DeferredItem<Item> PUDGE_APRON = REGISTRY.register("pudge_apron", () -> new PudgeApronItem.Chestplate());
	public static final DeferredItem<Item> UNDERWEAR = REGISTRY.register("underwear", () -> new UnderwearItem.Leggings());
	public static final DeferredItem<Item> EXPECTORATOR = REGISTRY.register("expectorator", () -> new ExpectoratorItem.Leggings());
	public static final DeferredItem<Item> MILITARY_BOOTS = REGISTRY.register("military_boots", () -> new MilitaryBootsItem.Boots());
	public static final DeferredItem<Item> DETONATOR = REGISTRY.register("detonator", () -> new DetonatorItem());
	public static final DeferredItem<Item> GRENADE_LAUNCHER = REGISTRY.register("grenade_launcher", () -> new GrenadeLauncherItem());
	public static final DeferredItem<Item> SMOKE_GRENADE = REGISTRY.register("smoke_smoke_grenade", () -> new SmokeGrenadeItem());
	public static final DeferredItem<Item> SMOKE_GRENADE_USED = REGISTRY.register("smoke_smoke_grenade_empty", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON)));
	public static final DeferredItem<Item> FART_GUN = REGISTRY.register("fart_gun", () -> new FartGunItem());
	public static final DeferredItem<Item> ROCKET = REGISTRY.register("rocket", () -> new RocketItem(new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> EMPTY_ROCKET = REGISTRY.register("empty_rocket", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON)));
	public static final DeferredItem<Item> UNFUELED_ROCKET = REGISTRY.register("unfueled_rocket", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON)));







	;
	public static final DeferredItem<Item> FART_BOTTLE = REGISTRY.register("fart_bottle", () -> new AbstractGasBottleItem(FartGasEmitterEntity.class));
	public static final DeferredItem<Item> POOP_BOTTLE = REGISTRY.register("poop_bottle", () -> new AbstractGasBottleItem(PoopGasEmitterEntity.class));
	private static DeferredItem<Item> block(DeferredBlock<Block> block) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
	}

}
