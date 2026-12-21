package net.svisvi.jigsawpp.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.item.init.ModItems;
import net.svisvi.jigsawpp.recipe.ModRecipes;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks for the changes made after the port review (run with ./gradlew runGameTestServer).
 */
@GameTestHolder(JigsawPpMod.MODID)
@PrefixGameTestTemplate(false)
public class PortFixTests {

    private static final ResourceLocation PADDLE_RECIPE = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "crafting/paddle_recipe");
    private static final ResourceLocation ARM_RECIPE = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "crafting/arm");

    /** The 3x3 grid contents (first matching item of each ingredient) that the shaped recipe accepts. */
    private static ItemStack[] grid(ShapedRecipe recipe) {
        ItemStack[] grid = new ItemStack[9];
        java.util.Arrays.fill(grid, ItemStack.EMPTY);
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        for (int y = 0; y < recipe.getHeight(); y++) {
            for (int x = 0; x < recipe.getWidth(); x++) {
                Ingredient ingredient = ingredients.get(x + y * recipe.getWidth());
                if (!ingredient.isEmpty()) grid[x + y * 3] = ingredient.getItems()[0].copy();
            }
        }
        return grid;
    }

    private static CraftingMenu openTable(GameTestHelper helper, ServerPlayer player, ItemStack[] grid) {
        player.getInventory().clearContent();
        CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(new BlockPos(4, 1, 7))));
        player.containerMenu = menu;
        for (int i = 0; i < 9; i++) {
            menu.getSlot(1 + i).set(grid[i].copy());
        }
        return menu;
    }

    private static int countInInventory(ServerPlayer player, Item item, List<Integer> perSlot) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
                perSlot.add(stack.getCount());
            }
        }
        return total;
    }

    private static int collectDropped(ServerLevel level, AABB area, Item item, List<Integer> perEntity) {
        int total = 0;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area, e -> e.getItem().is(item))) {
            total += entity.getItem().getCount();
            perEntity.add(entity.getItem().getCount());
            entity.discard();
        }
        return total;
    }

    private static boolean gridEmpty(CraftingMenu menu) {
        for (int i = 1; i <= 9; i++) {
            if (!menu.getSlot(i).getItem().isEmpty()) return false;
        }
        return true;
    }

    /**
     * paddle and arm give 2 items, as in 1.20.1: recipe data, crafting table (take with the mouse and place,
     * shift-click, close the table with the items on the cursor) and the crafter (into a chest and onto the ground).
     */
    @SuppressWarnings("removal")
    @GameTest(template = "arena", timeoutTicks = 100)
    public static void overstackCraftingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> failures = new ArrayList<>();
        ResourceLocation[] ids = {PADDLE_RECIPE, ARM_RECIPE};
        Item[] results = {ModItems.PADDLE.get(), ModItems.ARM.get()};
        ItemStack[][] grids = new ItemStack[2][];

        for (int r = 0; r < 2; r++) {
            RecipeHolder<?> holder = level.getRecipeManager().byKey(ids[r]).orElse(null);
            if (holder == null) {
                failures.add(ids[r] + " not loaded");
                continue;
            }
            if (holder.value().getType() != RecipeType.CRAFTING) failures.add(ids[r] + " type " + holder.value().getType());
            if (holder.value().getSerializer() != ModRecipes.SHAPED_OVERSTACK_SERIALIZER.get()) failures.add(ids[r] + " serializer " + holder.value().getSerializer());
            ItemStack out = holder.value().getResultItem(level.registryAccess());
            if (!out.is(results[r]) || out.getCount() != 2) failures.add(ids[r] + " result " + out);
            grids[r] = grid((ShapedRecipe) holder.value());
        }
        if (!failures.isEmpty()) {
            JigsawGameTests.report(helper, "overstack recipes", failures, 2);
            return;
        }

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(4.5, 1, 7.5));
        player.moveTo(playerPos.x, playerPos.y, playerPos.z);
        AABB aroundPlayer = new AABB(playerPos, playerPos).inflate(6);
        try {
            for (int r = 0; r < 2; r++) {
                Item item = results[r];
                String name = ids[r].getPath();

                // 1. Click the result slot, then put the cursor stack into two inventory slots one click each.
                CraftingMenu menu = openTable(helper, player, grids[r]);
                ItemStack shown = menu.getSlot(0).getItem();
                if (!shown.is(item) || shown.getCount() != 2) failures.add(name + ": result slot shows " + shown);
                menu.clicked(0, 0, ClickType.PICKUP, player);
                if (!menu.getCarried().is(item) || menu.getCarried().getCount() != 2) failures.add(name + ": cursor after taking " + menu.getCarried());
                if (!gridEmpty(menu)) failures.add(name + ": ingredients not used by taking the result");
                menu.clicked(10, 0, ClickType.PICKUP, player);
                menu.clicked(11, 0, ClickType.PICKUP, player);
                List<Integer> slots = new ArrayList<>();
                int got = countInInventory(player, item, slots);
                JigsawPpMod.LOGGER.info("[gametest] {}: take + place -> inventory {} (per slot {}), cursor {}", name, got, slots, menu.getCarried());
                if (got != 2 || !menu.getCarried().isEmpty() || slots.stream().anyMatch(c -> c > 1)) failures.add(name + ": take + place gave " + slots + ", cursor " + menu.getCarried());
                menu.removed(player);

                // 2. Take the result and close the table with it on the cursor.
                menu = openTable(helper, player, grids[r]);
                menu.clicked(0, 0, ClickType.PICKUP, player);
                menu.removed(player);
                slots = new ArrayList<>();
                got = countInInventory(player, item, slots);
                List<Integer> dropped = new ArrayList<>();
                int onGround = collectDropped(level, aroundPlayer, item, dropped);
                JigsawPpMod.LOGGER.info("[gametest] {}: take + close -> inventory {} (per slot {}), dropped {}", name, got, slots, dropped);
                if (got + onGround != 2 || slots.stream().anyMatch(c -> c > 1)) failures.add(name + ": take + close gave " + slots + ", dropped " + dropped);

                // 3. Shift-click the result.
                menu = openTable(helper, player, grids[r]);
                menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
                slots = new ArrayList<>();
                got = countInInventory(player, item, slots);
                dropped = new ArrayList<>();
                onGround = collectDropped(level, aroundPlayer, item, dropped);
                JigsawPpMod.LOGGER.info("[gametest] {}: shift-click -> inventory {} (per slot {}), dropped next to the player {}", name, got, slots, dropped);
                if (got + onGround != 2) failures.add(name + ": shift-click gave inventory " + slots + ", dropped " + dropped);
                if (!gridEmpty(menu)) failures.add(name + ": ingredients not used by shift-click");
                menu.removed(player);
            }
        } finally {
            player.getInventory().clearContent();
            level.getServer().getPlayerList().remove(player);
        }
        if (!failures.isEmpty()) {
            JigsawGameTests.report(helper, "overstack recipes", failures, 2);
            return;
        }

        // 4. Crafter: one dispensing onto the ground, one into a chest, for each recipe.
        BlockPos[] groundCrafters = {new BlockPos(1, 1, 1), new BlockPos(1, 1, 5)};
        BlockPos[] chestCrafters = {new BlockPos(5, 1, 1), new BlockPos(5, 1, 5)};
        for (int r = 0; r < 2; r++) {
            for (BlockPos pos : new BlockPos[]{groundCrafters[r], chestCrafters[r]}) {
                helper.setBlock(pos, Blocks.CRAFTER.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ORIENTATION, FrontAndTop.EAST_UP));
                CrafterBlockEntity crafter = helper.getBlockEntity(pos);
                for (int i = 0; i < 9; i++) crafter.setItem(i, grids[r][i].copy());
            }
            helper.setBlock(chestCrafters[r].east(), Blocks.CHEST);
        }
        for (int r = 0; r < 2; r++) {
            helper.setBlock(groundCrafters[r].above(), Blocks.REDSTONE_BLOCK);
            helper.setBlock(chestCrafters[r].above(), Blocks.REDSTONE_BLOCK);
        }
        helper.succeedWhen(() -> {
            for (int r = 0; r < 2; r++) {
                String name = ids[r].getPath();
                Item item = results[r];
                ChestBlockEntity chest = helper.getBlockEntity(chestCrafters[r].east());
                List<Integer> chestSlots = new ArrayList<>();
                int inChest = 0;
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    if (chest.getItem(i).is(item)) {
                        inChest += chest.getItem(i).getCount();
                        chestSlots.add(chest.getItem(i).getCount());
                    }
                }
                helper.assertTrue(inChest == 2, name + ": crafter -> chest has " + chestSlots);
                helper.assertTrue(chestSlots.stream().allMatch(c -> c == 1), name + ": chest slots " + chestSlots);
                AABB front = new AABB(helper.absolutePos(groundCrafters[r].east())).inflate(2.5);
                List<ItemEntity> entities = level.getEntitiesOfClass(ItemEntity.class, front, e -> e.getItem().is(item));
                int onGround = entities.stream().mapToInt(e -> e.getItem().getCount()).sum();
                helper.assertTrue(onGround == 2, name + ": crafter -> ground " + onGround);
                for (BlockPos pos : new BlockPos[]{groundCrafters[r], chestCrafters[r]}) {
                    CrafterBlockEntity crafter = helper.getBlockEntity(pos);
                    helper.assertTrue(crafter.isEmpty(), name + ": crafter ingredients not used at " + pos);
                }
                JigsawPpMod.LOGGER.info("[gametest] {}: crafter -> chest slots {}, ground item entities {}", name, chestSlots,
                        entities.stream().map(e -> e.getItem().getCount()).toList());
            }
        });
    }

    /**
     * Beaver staff right-click with no marked victim, with a victim that is gone and with a living victim:
     * no exception; the beavers around get no target, no target, the victim.
     */
    @GameTest(template = "arena")
    public static void beaverStaffVictim(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        net.svisvi.jigsawpp.entity.stone_beaver.StoneBeaverEntity beaver = helper.spawn(net.svisvi.jigsawpp.entity.init.ModEntities.STONE_BEAVER.get(), new BlockPos(4, 1, 4));
        beaver.setNoAi(true);
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 1, 5.5));
        player.moveTo(at.x, at.y, at.z);
        List<String> failures = new ArrayList<>();
        for (Item staffItem : new Item[]{ModItems.BEAVER_STAFF.get(), ModItems.BEAVER_STAFF_HONEY.get()}) {
            String name = staffItem.toString();
            ItemStack staff = new ItemStack(staffItem);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, staff);

            try {
                staffItem.use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
                if (beaver.getTarget() != null) failures.add(name + ": no victim -> target " + beaver.getTarget());
            } catch (RuntimeException e) {
                failures.add(name + ": no victim -> " + e);
            }

            net.minecraft.world.entity.animal.Pig pig = helper.spawn(net.minecraft.world.entity.EntityType.PIG, new BlockPos(2, 1, 2));
            net.svisvi.jigsawpp.item.pspack.BeaverStaffItem.setVictim(staff, pig);
            try {
                staffItem.use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
                if (beaver.getTarget() != pig) failures.add(name + ": living victim -> target " + beaver.getTarget());
            } catch (RuntimeException e) {
                failures.add(name + ": living victim -> " + e);
            }

            pig.discard();
            try {
                staffItem.use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
                if (beaver.getTarget() != null) failures.add(name + ": victim gone -> target " + beaver.getTarget());
            } catch (RuntimeException e) {
                failures.add(name + ": victim gone -> " + e);
            }
        }
        JigsawGameTests.report(helper, "beaver staff", failures, 2);
    }

    /**
     * Every purgen_factory recipe survives the network codec (server -> client recipe sync): purity, additionalTime
     * and the other values read back equal, and the codec reads exactly the bytes it wrote.
     */
    @GameTest(template = "arena")
    public static void purgenFactoryRecipeNetworkCodec(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> failures = new ArrayList<>();
        var recipes = level.getRecipeManager().getAllRecipesFor(net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe.Type.INSTANCE);
        for (RecipeHolder<net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe> holder : recipes) {
            net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe sent = holder.value();
            net.minecraft.network.RegistryFriendlyByteBuf buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess());
            net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe.Serializer.STREAM_CODEC.encode(buf, sent);
            net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe got = net.svisvi.jigsawpp.recipe.PurgenFactoryRecipe.Serializer.STREAM_CODEC.decode(buf);
            String id = holder.id().toString();
            JigsawPpMod.LOGGER.info("[gametest] {}: purity {} -> {}, additionalTime {} -> {}, malChance {} -> {}", id,
                    sent.getPurity(null), got.getPurity(null), sent.getAdditionalTime(null), got.getAdditionalTime(null), sent.getMalChance(null), got.getMalChance(null));
            if (got.getPurity(null) != sent.getPurity(null)) failures.add(id + " purity " + sent.getPurity(null) + " -> " + got.getPurity(null));
            if (got.getAdditionalTime(null) != sent.getAdditionalTime(null)) failures.add(id + " additionalTime " + sent.getAdditionalTime(null) + " -> " + got.getAdditionalTime(null));
            if (got.getMalChance(null) != sent.getMalChance(null)) failures.add(id + " malChance " + sent.getMalChance(null) + " -> " + got.getMalChance(null));
            if (!ItemStack.matches(got.getResultItem(null), sent.getResultItem(null))) failures.add(id + " result");
            if (!ItemStack.matches(got.getPotionStack(), sent.getPotionStack())) failures.add(id + " potion");
            if (!net.neoforged.neoforge.fluids.FluidStack.matches(got.getFluidStack(), sent.getFluidStack())) failures.add(id + " fluid");
            if (got.getIngredients().size() != sent.getIngredients().size()) failures.add(id + " ingredients");
            if (buf.readableBytes() != 0) failures.add(id + " " + buf.readableBytes() + " bytes left unread");
        }
        if (recipes.isEmpty()) failures.add("no purgen_factory recipes");
        JigsawGameTests.report(helper, "purgen_factory network codec", failures, recipes.size());
    }

    /**
     * Lenin bust keeps its bees over save -> load (the path a chunk takes when it unloads and loads again):
     * two bees go in, the block entity is saved and loaded into a new one, which then releases both bees.
     */
    @GameTest(template = "arena")
    public static void leninBustKeepsBees(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos bustPos = new BlockPos(4, 1, 4);
        helper.setBlock(bustPos, net.svisvi.jigsawpp.block.init.ModBlocks.LENIN_BUST.get());
        net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity bust = helper.getBlockEntity(bustPos);
        BlockPos flower = helper.absolutePos(new BlockPos(1, 1, 1));
        for (int i = 0; i < 2; i++) {
            net.minecraft.world.entity.animal.Bee bee = helper.spawn(net.minecraft.world.entity.EntityType.BEE, new BlockPos(4, 2, 2));
            bee.setSavedFlowerPos(flower);
            bust.addOccupant(bee);
            helper.assertTrue(bee.isRemoved(), "bee " + i + " did not go into the bust");
        }
        CompoundTag saved = bust.saveWithFullMetadata(level.registryAccess());
        net.minecraft.world.level.block.entity.BlockEntity loaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(
                helper.absolutePos(bustPos), bust.getBlockState(), saved, level.registryAccess());
        helper.assertTrue(loaded instanceof net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity, "reload type: " + loaded);
        net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity copy = (net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity) loaded;
        helper.assertTrue(copy.saveWithFullMetadata(level.registryAccess()).equals(saved), "save -> load -> save changed the data");
        copy.setLevel(level);
        List<net.minecraft.world.entity.Entity> released = copy.releaseAllOccupants(copy.getBlockState(),
                net.minecraft.world.level.block.entity.BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
        JigsawPpMod.LOGGER.info("[gametest] lenin bust: saved {}, released after reload {}", saved.getList("Bees", Tag.TAG_COMPOUND).size(), released.size());
        helper.assertTrue(released.size() == 2, "bees released after reload: " + released.size());
        for (net.minecraft.world.entity.Entity e : released) {
            helper.assertTrue(e instanceof net.minecraft.world.entity.animal.Bee b && flower.equals(b.getSavedFlowerPos()), "released bee lost its flower: " + e);
            e.discard();
        }
        helper.succeed();
    }
}
