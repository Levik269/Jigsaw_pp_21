package net.svisvi.jigsawpp.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.entity.PurgenFactoryBlockEntity;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.effect.init.ModEffects;
import net.svisvi.jigsawpp.init.ModDataComponents;
import net.svisvi.jigsawpp.item.init.ModItems;
import net.svisvi.jigsawpp.item.pilule.AbstractPiluleItem;
import net.svisvi.jigsawpp.procedures.ut.LegacyPotionUtils;
import net.svisvi.jigsawpp.recipe.ContainerRecipeInput;
import net.svisvi.jigsawpp.recipe.ElephantingRecipe;
import net.svisvi.jigsawpp.recipe.PurgenCatalystRecipe;
import net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Port checks for 1.21.1 (run with ./gradlew runGameTestServer). Template: data/jigsaw_pp/structure/arena.nbt
 * (9x6x9, stone floor). Each test reports every failing id at once instead of stopping at the first one.
 */
@GameTestHolder(JigsawPpMod.MODID)
@PrefixGameTestTemplate(false)
public class JigsawGameTests {

    private static List<ResourceLocation> modIds(net.minecraft.core.Registry<?> registry) {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation id : registry.keySet()) {
            if (id.getNamespace().equals(JigsawPpMod.MODID)) out.add(id);
        }
        out.sort(ResourceLocation::compareTo);
        return out;
    }

    private static void report(GameTestHelper helper, String what, List<String> failures, int total) {
        JigsawPpMod.LOGGER.info("[gametest] {}: {} checked, {} failed", what, total, failures.size());
        if (failures.isEmpty()) {
            helper.succeed();
        } else {
            failures.forEach(f -> JigsawPpMod.LOGGER.error("[gametest] {}: {}", what, f));
            helper.fail(what + ": " + failures.size() + " failures, first: " + failures.get(0));
        }
    }

    /** Every item: default stack and a stack carrying the mod's components survive save -> parse. */
    @GameTest(template = "arena")
    public static void itemsSaveAndLoad(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> failures = new ArrayList<>();
        List<ResourceLocation> ids = modIds(BuiltInRegistries.ITEM);
        for (ResourceLocation id : ids) {
            Item item = BuiltInRegistries.ITEM.get(id);
            try {
                ItemStack stack = new ItemStack(item);
                ItemStack decorated = stack.copy();
                decorated.set(ModDataComponents.PURITY.get(), 42);
                decorated.set(ModDataComponents.DURATION_BUFF.get(), 120);
                decorated.set(ModDataComponents.CHANCE.get(), true);
                LegacyPotionUtils.setCustomEffects(decorated, List.of(new MobEffectInstance(ModEffects.POOP, 100, 1)));
                for (ItemStack s : List.of(stack, decorated)) {
                    Tag saved = s.save(level.registryAccess());
                    ItemStack loaded = ItemStack.parseOptional(level.registryAccess(), (CompoundTag) saved);
                    if (!ItemStack.matches(s, loaded)) {
                        failures.add(id + " changed on save/load: " + s + " -> " + loaded + " " + s.getComponentsPatch() + " vs " + loaded.getComponentsPatch());
                    }
                }
            } catch (Exception e) {
                failures.add(id + " threw " + e);
            }
        }
        report(helper, "items", failures, ids.size());
    }

    /** Equal component values stack, different ones do not (pilules). */
    @GameTest(template = "arena")
    public static void piluleStacking(GameTestHelper helper) {
        ItemStack a = new ItemStack(ModItems.BASIC_PURGEN_PILULE.get());
        ItemStack b = new ItemStack(ModItems.BASIC_PURGEN_PILULE.get());
        AbstractPiluleItem.setPurity(30, a);
        AbstractPiluleItem.setPurity(30, b);
        AbstractPiluleItem.setDurationBuff(10, a);
        AbstractPiluleItem.setDurationBuff(10, b);
        helper.assertTrue(ItemStack.isSameItemSameComponents(a, b), "equal pilules must stack");
        AbstractPiluleItem.setPurity(31, b);
        helper.assertFalse(ItemStack.isSameItemSameComponents(a, b), "pilules with different purity must not stack");
        helper.assertTrue(AbstractPiluleItem.comparePilules(a, a.copy()), "comparePilules on equal stacks");
        helper.succeed();
    }

    /** Every block: placed, it is the block; broken with drops, nothing throws; drops are logged. */
    @GameTest(template = "arena", timeoutTicks = 200)
    public static void blocksPlaceAndBreak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> failures = new ArrayList<>();
        List<ResourceLocation> ids = modIds(BuiltInRegistries.BLOCK);
        BlockPos rel = new BlockPos(4, 2, 4);
        for (ResourceLocation id : ids) {
            Block block = BuiltInRegistries.BLOCK.get(id);
            try {
                BlockState state = block.defaultBlockState();
                helper.setBlock(rel, state);
                BlockPos abs = helper.absolutePos(rel);
                BlockState placed = level.getBlockState(abs);
                if (!placed.is(block)) {
                    // falling blocks / fluids may move or vanish at once; record what is there
                    if (!state.getFluidState().isEmpty() || placed.isAir()) {
                        JigsawPpMod.LOGGER.info("[gametest] block {} did not stay placed (now {})", id, placed);
                    } else {
                        failures.add(id + " placed as " + placed);
                    }
                }
                BlockEntity be = level.getBlockEntity(abs);
                List<ItemStack> drops = Block.getDrops(placed, level, abs, be);
                JigsawPpMod.LOGGER.info("[gametest] block {} drops {}", id, drops);
                level.destroyBlock(abs, true);
                helper.setBlock(rel, Blocks.AIR);
            } catch (Exception e) {
                failures.add(id + " threw " + e);
            }
        }
        report(helper, "blocks", failures, ids.size());
    }

    /** Every entity type: created, ticks for 100 ticks, saves and loads into the same type. */
    @GameTest(template = "arena", timeoutTicks = 300)
    public static void entitiesLiveAndSave(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> failures = new ArrayList<>();
        List<ResourceLocation> ids = modIds(BuiltInRegistries.ENTITY_TYPE);
        List<Entity> spawned = new ArrayList<>();
        for (ResourceLocation id : ids) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
            try {
                Entity e = type.create(level);
                if (e == null) {
                    failures.add(id + " create() returned null");
                    continue;
                }
                BlockPos p = helper.absolutePos(new BlockPos(4, 1, 4));
                e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
                e.setNoGravity(true);
                level.addFreshEntity(e);
                spawned.add(e);
                // round trip right after spawning too: projectiles and primed TNT remove themselves before 100 ticks
                CompoundTag first = new CompoundTag();
                e.saveWithoutId(first);
                first.putString("id", id.toString());
                Optional<Entity> back = EntityType.create(first, level);
                if (back.isEmpty() || back.get().getType() != type) {
                    failures.add(id + " did not load back right after spawn");
                }
            } catch (Exception ex) {
                failures.add(id + " spawn threw " + ex);
            }
        }
        helper.runAfterDelay(100, () -> {
            for (Entity e : spawned) {
                ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
                try {
                    CompoundTag tag = new CompoundTag();
                    if (!e.saveAsPassenger(tag) && !e.isRemoved()) {
                        tag = new CompoundTag();
                        e.saveWithoutId(tag);
                        tag.putString("id", id.toString());
                    }
                    if (tag.isEmpty()) {
                        JigsawPpMod.LOGGER.info("[gametest] entity {} removed itself before 100 ticks: {}", id, e.getRemovalReason());
                        continue;
                    }
                    Optional<Entity> loaded = EntityType.create(tag, level);
                    if (loaded.isEmpty() || loaded.get().getType() != e.getType()) {
                        failures.add(id + " did not load back from " + tag);
                    }
                } catch (Exception ex) {
                    failures.add(id + " save/load threw " + ex);
                }
                e.discard();
            }
            report(helper, "entities", failures, ids.size());
        });
    }

    /** Every effect: applied to a pig and ticking for 60 ticks without errors. */
    @GameTest(template = "arena", timeoutTicks = 200)
    public static void effectsApplyAndTick(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        List<ResourceLocation> ids = modIds(BuiltInRegistries.MOB_EFFECT);
        List<Pig> pigs = new ArrayList<>();
        int i = 0;
        for (ResourceLocation id : ids) {
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, id));
            try {
                Pig pig = helper.spawn(EntityType.PIG, new BlockPos(1 + (i % 7), 1, 1 + (i / 7)));
                pig.setInvulnerable(true);
                pig.addEffect(new MobEffectInstance(effect, 100, 0));
                if (!effect.value().isInstantenous() && !pig.hasEffect(effect)) {
                    failures.add(id + " was not applied");
                }
                pigs.add(pig);
            } catch (Exception e) {
                failures.add(id + " threw " + e);
            }
            i++;
        }
        helper.runAfterDelay(60, () -> report(helper, "effects", failures, ids.size()));
    }

    /** The three recipe types exist and give the results of their JSON files. */
    @GameTest(template = "arena")
    public static void customRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var rm = level.getRecipeManager();
        List<String> failures = new ArrayList<>();
        int elephanting = rm.getAllRecipesFor(ElephantingRecipe.Type.INSTANCE).size();
        int catalyst = rm.getAllRecipesFor(PurgenCatalystRecipe.Type.INSTANCE).size();
        int factory = rm.getAllRecipesFor(PurgenFactoryRecipe.Type.INSTANCE).size();
        JigsawPpMod.LOGGER.info("[gametest] recipes: elephanting {}, purgen_catalyst {}, purgen_factory {}", elephanting, catalyst, factory);
        if (elephanting != 5) failures.add("elephanting recipes: " + elephanting + " (expected 5)");
        if (catalyst != 13) failures.add("purgen_catalyst recipes: " + catalyst + " (expected 13)");
        // 12 json files, rad_purgen is disabled (.json.d), tomato needs farmersdelight:tomato (not present -> fails to load? see log)
        if (factory < 5) failures.add("purgen_factory recipes: " + factory);

        SimpleContainer slon = new SimpleContainer(2);
        slon.setItem(0, new ItemStack(ModItems.SLON_GUN.get()));
        Optional<RecipeHolder<ElephantingRecipe>> e = rm.getRecipeFor(ElephantingRecipe.Type.INSTANCE, new ContainerRecipeInput(slon), level);
        if (e.isEmpty() || !e.get().value().getResultItem(level.registryAccess()).is(ModItems.SLONGUN_GREEN.get())) {
            failures.add("elephanting slon_gun -> slon_gun_green: " + e);
        }

        SimpleContainer blaze = new SimpleContainer(1);
        blaze.setItem(0, new ItemStack(Items.BLAZE_POWDER));
        Optional<RecipeHolder<PurgenCatalystRecipe>> c = rm.getRecipeFor(PurgenCatalystRecipe.Type.INSTANCE, new ContainerRecipeInput(blaze), level);
        if (c.isEmpty()) {
            failures.add("purgen_catalyst for blaze_powder not found");
        } else {
            PurgenCatalystRecipe r = c.get().value();
            if (r.getPurityK(null) != 2.5f || r.getAdditionalTimeK(null) != 2.5f || r.getMalChanceK(null) != 3.0f) {
                failures.add("blaze_powder catalyst numbers: " + r.getPurityK(null) + " " + r.getAdditionalTimeK(null) + " " + r.getMalChanceK(null));
            }
            if (!r.getResultItem(null).isEmpty()) failures.add("blaze_powder catalyst result should be empty (count 0): " + r.getResultItem(null));
            if (r.getEffects().size() != 1 || !r.getEffects().get(0).getEffect().is(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE)
                    || r.getEffects().get(0).getDuration() != 400) {
                failures.add("blaze_powder catalyst effects: " + r.getEffects());
            }
        }

        SimpleContainer eggs = new SimpleContainer(2);
        eggs.setItem(0, new ItemStack(Items.EGG));
        eggs.setItem(1, new ItemStack(ModItems.BEAWEED_BLOCK.get()));
        Optional<PurgenFactoryRecipe> f = PurgenFactoryBlockEntity.getRecipeFor(PurgenFactoryRecipe.Type.INSTANCE, eggs, level, new FluidStack(Fluids.WATER, 1000));
        if (f.isEmpty()) {
            failures.add("purgen_factory egg + beaweed_block + water not found");
        } else {
            PurgenFactoryRecipe r = f.get();
            if (r.getPurity(null) != 60 || r.getAdditionalTime(null) != 40 || r.getMalChance(null) != 0.05f
                    || !r.getResultItem(null).is(ModItems.BASIC_PURGEN_PILULE.get()) || r.getFluidStack().getAmount() != 1000) {
                failures.add("egg_purgen numbers: purity " + r.getPurity(null) + " time " + r.getAdditionalTime(null) + " mal " + r.getMalChance(null));
            }
        }
        report(helper, "recipes", failures, 3);
    }

    /** Pilule purity/duration_buff: Purgative lasts duration + duration_buff, tooltip-independent. */
    @GameTest(template = "arena")
    public static void piluleEffects(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Pig pig = helper.spawn(EntityType.PIG, new BlockPos(4, 1, 4));
        ItemStack pilule = new ItemStack(ModItems.BASIC_PURGEN_PILULE.get());
        AbstractPiluleItem.setPurity(10, pilule);
        AbstractPiluleItem.setDurationBuff(300, pilule);
        AbstractPiluleItem item = (AbstractPiluleItem) pilule.getItem();
        helper.assertTrue(item.purity(pilule) == 10, "purity read back");
        ItemStack ret = pilule.getItem().finishUsingItem(pilule, level, pig);
        MobEffectInstance purgative = pig.getEffect(ModEffects.PURGATIVE);
        // AbstractPiluleItem: duration() + duration_buff; BasicPurgenPiluleItem duration 200 (food effect may refresh it)
        helper.assertTrue(purgative != null, "pilule must give purgative");
        helper.assertTrue(purgative.getDuration() >= 499, "purgative duration " + purgative.getDuration() + " < 200 + 300");
        helper.succeed();
    }

    /** Purgen factory: heated, it crafts a pilule from egg + beaweed block + water, then saves and loads its state. */
    @GameTest(template = "arena", timeoutTicks = 400)
    public static void purgenFactoryCycle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos heatSource = new BlockPos(4, 1, 4);
        helper.setBlock(heatSource, ModBlocks.CREATIVE_HEAT_SOURCE.get());
        helper.setBlock(heatSource.above(), ModBlocks.FACTORY_HEATER.get());
        helper.setBlock(heatSource.above(2), ModBlocks.PURGEN_FACTORY.get());
        PurgenFactoryBlockEntity be = helper.getBlockEntity(heatSource.above(2));
        be.setItem(0, new ItemStack(Items.EGG));
        be.setItem(1, new ItemStack(ModItems.BEAWEED_BLOCK.get()));
        be.setItem(2, new ItemStack(Items.BREAD));
        be.setItem(5, new ItemStack(ModItems.EMPTY_PILULE.get(), 4));
        be.FLUID_TANK.fill(new FluidStack(Fluids.WATER, 3000), IFluidHandler.FluidAction.EXECUTE);

        // capabilities: every side gives handlers like the 1.20.1 getCapability did
        BlockPos abs = helper.absolutePos(heatSource.above(2));
        for (Direction d : Direction.values()) {
            helper.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, abs, d) != null, "item handler " + d);
            helper.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, abs, d) != null, "fluid handler " + d);
        }

        helper.succeedWhen(() -> {
            ItemStack out = be.getItem(6);
            helper.assertTrue(!out.isEmpty(), "no output yet");
            helper.assertTrue(out.is(net.minecraft.tags.ItemTags.create(ResourceLocation.parse("jigsaw_pp:pilules"))), "output is not a pilule: " + out);
            CompoundTag saved = be.saveWithFullMetadata(level.registryAccess());
            BlockEntity copy = BlockEntity.loadStatic(abs, be.getBlockState(), saved, level.registryAccess());
            helper.assertTrue(copy instanceof PurgenFactoryBlockEntity, "reload type");
            PurgenFactoryBlockEntity c = (PurgenFactoryBlockEntity) copy;
            for (int slot = 0; slot < 8; slot++) {
                helper.assertTrue(ItemStack.matches(be.getItem(slot), c.getItem(slot)), "slot " + slot + " changed on reload");
            }
            helper.assertTrue(FluidStack.matches(be.getFluidStack(), c.getFluidStack()), "fluid changed on reload: " + be.getFluidStack() + " vs " + c.getFluidStack());
            helper.assertTrue(be.getFluidStack().getAmount() == 2000, "water used: " + be.getFluidStack().getAmount());
        });
    }
}
