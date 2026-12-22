package net.svisvi.jigsawpp.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.block.tntpot.TntPotBlock;
import net.svisvi.jigsawpp.entity.tntpot.PrimedTntPot;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks for the reports from the 1.21.1 playtest (run with ./gradlew runGameTestServer).
 */
@GameTestHolder(JigsawPpMod.MODID)
@PrefixGameTestTemplate(false)
public class PlaytestReportTests {

    /** Dirt floor at y=0 over the whole 9x9 arena, air above it. */
    private static void flatArena(GameTestHelper helper, net.minecraft.world.level.block.Block floor) {
        for (int x = 0; x < 9; x++) for (int z = 0; z < 9; z++) {
            helper.setBlock(new BlockPos(x, 0, z), floor);
            for (int y = 1; y < 6; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        }
    }

    private static AABB all(GameTestHelper helper) {
        return new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(16);
    }

    /**
     * Entities in fat for 15 ticks (fat source hardens into fat_block after about 30): nothing may throw.
     * The player is a mock Player ticked by hand, so no packets go out.
     */
    @GameTest(template = "arena", timeoutTicks = 60)
    public static void fatDoesNotCrash(GameTestHelper helper) {
        for (int x = 2; x <= 6; x++) for (int z = 2; z <= 6; z++) for (int y = 1; y <= 2; y++) {
            helper.setBlock(new BlockPos(x, y, z), ModBlocks.FAT_FLUID_BLOCK.get().defaultBlockState());
        }
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(4, 1, 4));
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 1, 3))));
        ItemEntity item = new ItemEntity(helper.getLevel(), 0, 0, 0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD));
        item.moveTo(Vec3.atCenterOf(helper.absolutePos(new BlockPos(5, 2, 5))));
        helper.getLevel().addFreshEntity(item);
        helper.onEachTick(player::tick);
        helper.runAfterDelay(15, () -> {
            JigsawPpMod.LOGGER.info("[gametest] fat: zombie inFluid={} onFire={}, player inFluid={} onFire={} eyeInFluid={} alive={}, item inFluid={}",
                    zombie.isInFluidType(), zombie.isOnFire(), player.isInFluidType(), player.isOnFire(),
                    player.isEyeInFluidType(net.svisvi.jigsawpp.fluid.init.ModFluidTypes.FAT_TYPE.get()), player.isAlive(), item.isInFluidType());
            helper.assertTrue(zombie.isInFluidType() && player.isInFluidType(), "entities are not in the fat");
            helper.succeed();
        });
    }

    /**
     * A 3x3 layer of tntpot blocks on flat ground, the middle one lit: once it goes off, the others must be primed
     * and blow up too. Before the fix 5 of the 8 were left standing (the blast came from under the pot).
     */
    @GameTest(template = "arena", timeoutTicks = 260, batch = "tntpot_chain")
    public static void tntpotChainReaction(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        flatArena(helper, Blocks.DIRT);
        List<BlockPos> pots = new ArrayList<>();
        for (int x = 3; x <= 5; x++) for (int z = 3; z <= 5; z++) {
            BlockPos p = new BlockPos(x, 1, z);
            helper.setBlock(p, ModBlocks.TNTPOT.get());
            pots.add(p);
        }
        BlockPos middle = new BlockPos(4, 1, 4);
        TntPotBlock.explode(level, helper.absolutePos(middle));
        level.removeBlock(helper.absolutePos(middle), false);
        int[] primedSeen = {0};
        helper.onEachTick(() -> primedSeen[0] = Math.max(primedSeen[0], level.getEntitiesOfClass(PrimedTntPot.class, all(helper)).size()));
        helper.runAfterDelay(250, () -> {
            int left = 0;
            for (BlockPos p : pots) if (helper.getBlockState(p).is(ModBlocks.TNTPOT.get())) left++;
            JigsawPpMod.LOGGER.info("[gametest] tntpot chain: most primed at once {}, tntpot blocks left {}", primedSeen[0], left);
            helper.assertTrue(left == 0, "tntpot blocks left after the chain: " + left + " of 8 (most primed at once " + primedSeen[0] + ")");
            helper.succeed();
        });
    }

    /**
     * Eight pots around a TNT-strength blast on flat ground: every one of them must be destroyed and primed
     * (wasExploded), which is what lets a chain reaction carry on.
     */
    private static void ringOfPots(GameTestHelper helper, net.minecraft.world.level.block.Block block, Class<? extends net.minecraft.world.entity.Entity> primedClass) {
        ServerLevel level = helper.getLevel();
        flatArena(helper, Blocks.DIRT);
        for (int x = 3; x <= 5; x++) for (int z = 3; z <= 5; z++) if (x != 4 || z != 4) helper.setBlock(new BlockPos(x, 1, z), block);
        Vec3 c = Vec3.atCenterOf(helper.absolutePos(new BlockPos(4, 1, 4)));
        level.explode(null, c.x, c.y, c.z, 4, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        int left = 0;
        for (int x = 3; x <= 5; x++) for (int z = 3; z <= 5; z++) if (helper.getBlockState(new BlockPos(x, 1, z)).is(block)) left++;
        int primed = level.getEntitiesOfClass(primedClass, all(helper)).size();
        JigsawPpMod.LOGGER.info("[gametest] ring of {}: left {}, primed {}", block, left, primed);
        level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all(helper), e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        helper.assertTrue(left == 0 && primed == 8, block + ": left " + left + ", primed " + primed);
        helper.succeed();
    }

    @GameTest(template = "arena", batch = "ring_tntpot")
    public static void tntpotRingIsPrimed(GameTestHelper helper) {
        ringOfPots(helper, ModBlocks.TNTPOT.get(), PrimedTntPot.class);
    }

    @GameTest(template = "arena", batch = "ring_nuclear_teapot")
    public static void nuclearTeapotRingIsPrimed(GameTestHelper helper) {
        ringOfPots(helper, ModBlocks.NUCLEAR_TEAPOT.get(), net.svisvi.jigsawpp.entity.tntpot.PrimedNuclearTeapot.class);
    }

    /** A bee put into the Lenin bust by day must come out again after its 600 ticks. */
    @GameTest(template = "arena", timeoutTicks = 900)
    public static void leninReleasesBees(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.setDayTime(1000);
        level.setWeatherParameters(6000, 0, false, false);
        BlockPos bustPos = new BlockPos(4, 2, 4);
        helper.setBlock(bustPos, ModBlocks.LENIN_BUST.get());
        helper.setBlock(bustPos.north(), Blocks.AIR);
        LeninBustBlockEntity bust = helper.getBlockEntity(bustPos);
        Bee bee = helper.spawn(EntityType.BEE, new BlockPos(4, 2, 2));
        bust.addOccupant(bee);
        helper.assertTrue(bee.isRemoved(), "bee did not go into the bust");
        JigsawPpMod.LOGGER.info("[gametest] lenin: facing {}, block in front {}", helper.getBlockState(bustPos), helper.getBlockState(bustPos.relative(helper.getBlockState(bustPos).getValue(net.svisvi.jigsawpp.block.lenin_bust.LeninBustBlock.FACING))));
        helper.succeedWhen(() -> {
            List<Bee> bees = level.getEntitiesOfClass(Bee.class, all(helper));
            helper.assertTrue(!bees.isEmpty(), "no bee out yet");
            JigsawPpMod.LOGGER.info("[gametest] lenin: bee out at tick {}", helper.getTick());
            bees.forEach(Bee::discard);
        });
    }

    /**
     * The whole bee cycle through the AI: a bee whose home is the bust flies in at night (vanilla goals only),
     * and when day comes it must fly out again.
     */
    @GameTest(template = "arena", timeoutTicks = 1600, batch = "lenin_cycle")
    public static void leninBeeCycle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        flatArena(helper, Blocks.GRASS_BLOCK);
        level.setDayTime(14000);
        level.setWeatherParameters(6000, 0, false, false);
        BlockPos bustPos = new BlockPos(4, 1, 4);
        helper.setBlock(bustPos, ModBlocks.LENIN_BUST.get());
        BlockPos abs = helper.absolutePos(bustPos);
        Bee bee = helper.spawn(EntityType.BEE, new BlockPos(4, 3, 1));
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        bee.saveWithoutId(tag);
        tag.put("hive_pos", net.minecraft.nbt.NbtUtils.writeBlockPos(abs));
        bee.load(tag);
        int[] phase = {0};
        int[] at = {0};
        helper.onEachTick(() -> {
            long t = helper.getTick();
            List<Bee> bees = level.getEntitiesOfClass(Bee.class, all(helper));
            if (phase[0] == 0 && bees.isEmpty()) {
                phase[0] = 1; at[0] = (int) t;
                JigsawPpMod.LOGGER.info("[gametest] lenin cycle: bee went in at tick {} (night)", t);
                level.setDayTime(1000);
            } else if (phase[0] == 1 && !bees.isEmpty()) {
                phase[0] = 2;
                Bee out = bees.get(0);
                JigsawPpMod.LOGGER.info("[gametest] lenin cycle: bee came out at tick {} ({} ticks inside), at {} hive {}", t, t - at[0], helper.relativePos(out.blockPosition()), out.getHivePos());
                bees.forEach(Bee::discard);
                helper.succeed();
            } else if (t == 1590) {
                JigsawPpMod.LOGGER.info("[gametest] lenin cycle: phase {} at the end, bees around {}", phase[0], bees.size());
                helper.fail(phase[0] == 0 ? "the bee never went into the bust" : "the bee went in and never came out");
            }
        });
    }
}
