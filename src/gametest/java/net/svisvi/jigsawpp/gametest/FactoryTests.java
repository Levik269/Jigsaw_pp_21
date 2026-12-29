package net.svisvi.jigsawpp.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.entity.PurgenFactoryBlockEntity;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.item.init.ModItems;

/** Purgen factory (playtest 29.12: "brews nothing, whistles even when empty"). */
@GameTestHolder(JigsawPpMod.MODID)
@PrefixGameTestTemplate(false)
public class FactoryTests {

    private static PurgenFactoryBlockEntity factory(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 1, 4), ModBlocks.CREATIVE_HEAT_SOURCE.get());
        helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.FACTORY_HEATER.get());
        helper.setBlock(new BlockPos(4, 3, 4), ModBlocks.PURGEN_FACTORY.get());
        return (PurgenFactoryBlockEntity) helper.getBlockEntity(new BlockPos(4, 3, 4));
    }

    private static boolean canCraft(PurgenFactoryBlockEntity be) {
        return be.canCraft();
    }

    /** egg + beaweed_block + bread + empty pilule + 1000 water -> basic purgen pilule after ~156 ticks. */
    @GameTest(template = "arena", timeoutTicks = 400)
    public static void factoryBrewsEggPurgen(GameTestHelper helper) {
        PurgenFactoryBlockEntity be = factory(helper);
        be.setItem(0, new ItemStack(Items.EGG, 4));
        be.setItem(1, new ItemStack(ModBlocks.BEAWEED_BLOCK.get(), 4));
        be.setItem(2, new ItemStack(Items.BREAD, 4));
        be.setItem(5, new ItemStack(ModItems.EMPTY_PILULE.get(), 4));
        be.FLUID_TANK.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        JigsawPpMod.LOGGER.info("[gametest] factory: canCraft={}", canCraft(be));
        helper.succeedWhen(() -> {
            ItemStack out = be.getItem(6);
            helper.assertTrue(!out.isEmpty(), "no output yet, canCraft=" + canCraft(be) + " progress=" + be.getProgress() + " slots=" + be.getItem(0) + "," + be.getItem(1) + "," + be.getItem(2) + "," + be.getItem(3) + "," + be.getItem(5) + " fluid=" + be.getFluidStack().getAmount());
            JigsawPpMod.LOGGER.info("[gametest] factory output {} at tick {}", out, helper.getTick());
        });
    }

    /** Fluid only, nothing in the slots: the factory must not run (it whistles while it runs). */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void emptyFactoryIdle(GameTestHelper helper) {
        PurgenFactoryBlockEntity be = factory(helper);
        be.FLUID_TANK.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(canCraft(be), "empty factory can craft");
            // the slots after a GUI round trip are not ItemStack.EMPTY instances but empty stacks
            be.setItem(0, new ItemStack(Items.EGG, 1));
            be.removeItem(0, 1);
            be.setItem(3, ItemStack.EMPTY.copy());
            helper.assertFalse(canCraft(be), "factory with emptied slots can craft");
            helper.succeed();
        });
    }

    private record Setup(String name, ItemStack in0, ItemStack in1, ItemStack food1, ItemStack food2, ItemStack catalyst,
                         net.minecraft.world.level.material.Fluid fluid) {}

    private static ItemStack st(net.minecraft.world.level.ItemLike item) {
        return new ItemStack(item, 4);
    }

    private static void matrix(GameTestHelper helper, java.util.List<Setup> setups) {
        java.util.List<PurgenFactoryBlockEntity> bes = new java.util.ArrayList<>();
        for (int i = 0; i < setups.size(); i++) {
            Setup su = setups.get(i);
            BlockPos base = new BlockPos(1 + (i % 3) * 3, 1, 1 + (i / 3) * 3);
            helper.setBlock(base, ModBlocks.CREATIVE_HEAT_SOURCE.get());
            helper.setBlock(base.above(), ModBlocks.FACTORY_HEATER.get());
            helper.setBlock(base.above(2), ModBlocks.PURGEN_FACTORY.get());
            PurgenFactoryBlockEntity be = (PurgenFactoryBlockEntity) helper.getBlockEntity(base.above(2));
            be.setItem(0, su.in0().copy());
            be.setItem(1, su.in1().copy());
            be.setItem(2, su.food1().copy());
            if (!su.food2().isEmpty()) be.setItem(3, su.food2().copy());
            if (!su.catalyst().isEmpty()) be.setItem(4, su.catalyst().copy());
            be.setItem(5, new ItemStack(ModItems.EMPTY_PILULE.get(), 4));
            be.FLUID_TANK.fill(new FluidStack(su.fluid(), 8000), IFluidHandler.FluidAction.EXECUTE);
            bes.add(be);
        }
        helper.runAfterDelay(700, () -> {
            int bad = 0;
            for (int i = 0; i < setups.size(); i++) {
                PurgenFactoryBlockEntity be = bes.get(i);
                boolean removed = be.isRemoved();
                JigsawPpMod.LOGGER.info("[gametest] factory matrix {}: removed={} out={} left in0={} food1={} pilules={} fluid={} canCraft={} progress={}",
                        setups.get(i).name(), removed, be.getItem(6), be.getItem(0).getCount(), be.getItem(2).getCount(),
                        be.getItem(5).getCount(), be.getFluidStack().getAmount(), removed ? "-" : be.canCraft(), be.getProgress());
                if (!removed && be.getItem(6).isEmpty()) bad++;
            }
            helper.assertTrue(bad == 0, bad + " factories brewed nothing, see log");
            helper.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 800, batch = "factory_matrix_a")
    public static void factoryMatrixRecipes(GameTestHelper helper) {
        var water = Fluids.WATER;
        var ponos = net.svisvi.jigsawpp.fluid.init.ModFluids.PONOS.get();
        matrix(helper, java.util.List.of(
                new Setup("egg+bread", st(Items.EGG), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.BREAD), ItemStack.EMPTY, ItemStack.EMPTY, water),
                new Setup("egg+bread+apple", st(Items.EGG), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.BREAD), st(Items.APPLE), ItemStack.EMPTY, water),
                new Setup("egg+bread+bread", st(Items.EGG), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.BREAD), st(Items.BREAD), ItemStack.EMPTY, water),
                new Setup("flesh+beef", st(Items.ROTTEN_FLESH), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.COOKED_BEEF), ItemStack.EMPTY, ItemStack.EMPTY, water),
                new Setup("flesh+rotten(effects)", st(Items.ROTTEN_FLESH), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.ROTTEN_FLESH), st(Items.SPIDER_EYE), ItemStack.EMPTY, water),
                new Setup("gruel+carrot", st(ModItems.GRUEL.get()), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.CARROT), ItemStack.EMPTY, ItemStack.EMPTY, water),
                new Setup("poop+sweetbread", st(ModItems.SWEET_BREAD.get()), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.BREAD), ItemStack.EMPTY, ItemStack.EMPTY, ponos),
                new Setup("egg+golden_apple", st(Items.EGG), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.GOLDEN_APPLE), ItemStack.EMPTY, ItemStack.EMPTY, water),
                new Setup("egg+bread+redstone", st(Items.EGG), st(ModBlocks.BEAWEED_BLOCK.get()), st(Items.BREAD), ItemStack.EMPTY, st(Items.REDSTONE), water)));
    }

    /**
     * Second batch with the first pilule still in the output (random purity, does not stack): the factory waits
     * without consuming anything, and puts the batch out once the output is taken.
     */
    @GameTest(template = "arena", timeoutTicks = 500)
    public static void factoryWaitsForOutput(GameTestHelper helper) {
        PurgenFactoryBlockEntity be = factory(helper);
        be.setItem(0, new ItemStack(Items.EGG, 4));
        be.setItem(1, new ItemStack(ModBlocks.BEAWEED_BLOCK.get(), 4));
        be.setItem(2, new ItemStack(Items.BREAD, 4));
        be.setItem(5, new ItemStack(ModItems.EMPTY_PILULE.get(), 4));
        be.FLUID_TANK.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        helper.runAfterDelay(250, () -> {
            ItemStack first = be.getItem(6);
            JigsawPpMod.LOGGER.info("[gametest] factory wait: out={} purity={} eggs={} progress={}", first,
                    first.get(net.svisvi.jigsawpp.init.ModDataComponents.PURITY), be.getItem(0).getCount(), be.getProgress());
            helper.assertTrue(!first.isEmpty(), "no first pilule");
            int eggs = be.getItem(0).getCount();
            be.removeItem(6, 64);
            helper.runAfterDelay(15, () -> {
                JigsawPpMod.LOGGER.info("[gametest] factory wait: after taking the output out={} eggs {} -> {} progress={}",
                        be.getItem(6), eggs, be.getItem(0).getCount(), be.getProgress());
                helper.assertTrue(!be.getItem(6).isEmpty() && be.getItem(0).getCount() == eggs - 1,
                        "waiting batch was not put out after the output slot was emptied");
                helper.succeed();
            });
        });
    }

    /** Soul fire (does not burn out) under the heater (heat 0.1, as fire): 0.5 progress a tick, used to be rounded to 0 forever. */
    @GameTest(template = "arena", timeoutTicks = 1800, batch = "factory_fire")
    public static void factoryOnFireFinishes(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 0, 4), Blocks.SOUL_SOIL);
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.SOUL_FIRE);
        helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.FACTORY_HEATER.get());
        helper.setBlock(new BlockPos(4, 3, 4), ModBlocks.PURGEN_FACTORY.get());
        PurgenFactoryBlockEntity be = (PurgenFactoryBlockEntity) helper.getBlockEntity(new BlockPos(4, 3, 4));
        be.setItem(0, new ItemStack(Items.EGG, 1));
        be.setItem(1, new ItemStack(ModBlocks.BEAWEED_BLOCK.get(), 1));
        be.setItem(2, new ItemStack(Items.BREAD, 1));
        be.setItem(5, new ItemStack(ModItems.EMPTY_PILULE.get(), 1));
        be.FLUID_TANK.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        for (int t = 100; t <= 1700; t += 200) {
            final int tt = t;
            helper.runAfterDelay(t, () -> JigsawPpMod.LOGGER.info("[gametest] factory on fire: tick {} progress {} below heater {} out {}",
                    tt, be.getProgress(), helper.getBlockState(new BlockPos(4, 1, 4)), be.getItem(6)));
        }
        helper.succeedWhen(() -> {
            helper.assertTrue(!be.getItem(6).isEmpty(), "not finished, progress " + be.getProgress());
            JigsawPpMod.LOGGER.info("[gametest] factory on fire: {} at tick {}", be.getItem(6), helper.getTick());
        });
    }

    /** Plates (playtest 29.12): sweet bread on an empty plate, taken back with an empty hand; other items do nothing. */
    @GameTest(template = "arena", timeoutTicks = 20)
    public static void plateSweetBread(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.PLATE_EMPTY.get());
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 3));
        helper.useBlock(pos, player);
        helper.assertBlockPresent(ModBlocks.PLATE_EMPTY.get(), pos);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.SWEET_BREAD.get(), 3));
        helper.useBlock(pos, player);
        helper.assertBlockPresent(ModBlocks.PLATE_BREAD.get(), pos);
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "sweet bread not taken from the hand: " + player.getMainHandItem());
        helper.useBlock(pos, player); // hand not empty: nothing
        helper.assertBlockPresent(ModBlocks.PLATE_BREAD.get(), pos);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(pos, player);
        helper.assertBlockPresent(ModBlocks.PLATE_EMPTY.get(), pos);
        helper.assertTrue(player.getMainHandItem().is(ModItems.SWEET_BREAD.get()) && player.getMainHandItem().getCount() == 1,
                "sweet bread not given back: " + player.getMainHandItem());
        helper.succeed();
    }

    /**
     * Crash 29.12 (crystal pilule from the purgen gun, client kicked): fart gas damage named the owner stored in the
     * shared static gas object, which a client-side emitter had set to LocalPlayer. Now each emitter passes its own.
     */
    @GameTest(template = "arena", timeoutTicks = 60)
    public static void fartGasOwnerPerEmitter(GameTestHelper helper) {
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        net.minecraft.world.entity.player.Player owner = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var withOwner = new net.svisvi.jigsawpp.entity.emitters.FartGasEmitterEntity(level, 0, 0, 0, 1f, 200);
        withOwner.setOwner(owner); // the old code wrote this into FartGasEmitterEntity.DEFAULT_GAS
        var ownerless = new net.svisvi.jigsawpp.entity.emitters.FartGasEmitterEntity(level, 0, 0, 0, 1f, 200);
        net.minecraft.world.entity.npc.Villager a = helper.spawn(net.minecraft.world.entity.EntityType.VILLAGER, new BlockPos(2, 1, 2));
        net.minecraft.world.entity.npc.Villager b = helper.spawn(net.minecraft.world.entity.EntityType.VILLAGER, new BlockPos(6, 1, 6));
        a.invulnerableTime = 0; b.invulnerableTime = 0;
        ownerless.effectForEach(a);
        withOwner.effectForEach(b);
        var srcA = a.getLastDamageSource();
        var srcB = b.getLastDamageSource();
        JigsawPpMod.LOGGER.info("[gametest] fart gas: ownerless -> {}, with owner -> {}",
                srcA == null ? null : srcA.getEntity(), srcB == null ? null : srcB.getEntity());
        helper.assertTrue(srcA != null && srcA.getEntity() == null, "ownerless gas blamed " + (srcA == null ? "no damage" : srcA.getEntity()));
        helper.assertTrue(srcB != null && srcB.getEntity() == owner, "owned gas did not blame its owner");
        helper.succeed();
    }
}
