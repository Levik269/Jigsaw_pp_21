package net.svisvi.jigsawpp.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.svisvi.jigsawpp.init.ModDataComponents;
import net.svisvi.jigsawpp.item.ut.PurgenBundleTooltip;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class PurgenBundleItem extends BundleItem {
    private static final String TAG_ITEMS = "jigsaw_pp:pilules";
    public static final int MAX_WEIGHT = 32;
    private static final int BUNDLE_IN_BUNDLE_WEIGHT = 4;
    //private static final int BAR_COLOR = Mth.color(0.4F, 0.4F, 1.0F);
    private static final int BAR_COLOR = Mth.color(0.831F, 0.765F, 0.184F);

    public PurgenBundleItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON)
                .food((new FoodProperties.Builder()).nutrition(0).saturationModifier(0f).alwaysEdible()/* .meat(): since 1.20.5 -> item tag #minecraft:meat */
                        .build()));
    }

    public static float getFullnessDisplay(ItemStack pStack) {
        return (float)getContentWeight(pStack) / MAX_WEIGHT;
    }

    public boolean overrideStackedOnOther(ItemStack pStack, Slot pSlot, ClickAction pAction, Player pPlayer) {
        if (pStack.getCount() != 1 || pAction != ClickAction.SECONDARY) {
            return false;
        } else {
            ItemStack itemstack = pSlot.getItem();
            if (itemstack.isEmpty()) {
                this.playRemoveOneSound(pPlayer);
                removeOne(pStack).ifPresent((p_150740_) -> {
                    add(pStack, pSlot.safeInsert(p_150740_));
                });
            } else if (itemstack.getItem().canFitInsideContainerItems()) {
                if (itemstack.is(ItemTags.create(ResourceLocation.parse("jigsaw_pp:pilules")))) {
                    int i = (MAX_WEIGHT - getContentWeight(pStack)) / getWeight(itemstack);
                    int j = add(pStack, pSlot.safeTake(itemstack.getCount(), i, pPlayer));
                    if (j > 0) {
                        this.playInsertSound(pPlayer);
                    }
                }
            }

            return true;
        }
    }

    public boolean overrideOtherStackedOnMe(ItemStack pStack, ItemStack pOther, Slot pSlot, ClickAction pAction, Player pPlayer, SlotAccess pAccess) {
        if (pStack.getCount() != 1) return false;
        if (pAction == ClickAction.SECONDARY && pSlot.allowModification(pPlayer)) {
            if (pOther.isEmpty()) {
                removeOne(pStack).ifPresent((p_186347_) -> {
                    this.playRemoveOneSound(pPlayer);
                    pAccess.set(p_186347_);
                });
            } else {
                if (pOther.is(ItemTags.create(ResourceLocation.parse("jigsaw_pp:pilules")))) {
                    int i = add(pStack, pOther);
                    if (i > 0) {
                        this.playInsertSound(pPlayer);
                        pOther.shrink(i);
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
        this.stopUsing(entity);
        ItemStack stack = ItemStack.EMPTY;
        if (entity instanceof Player player) {
            stack = useFirst(itemstack, player);
        }
        stack.getItem().finishUsingItem(stack, world, entity);
//        System.out.println(stack.toString());
//        System.out.println(stack.getItem().toString());

        return itemstack;
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see
     * {@link}.
     */
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
//        InteractionResultHolder<ItemStack> ar = super.use(pLevel, pPlayer, pUsedHand);
//        ItemStack itemStack = ar.getObject();
//        ItemStack itemstack = pPlayer.getItemInHand(pUsedHand);
//
//        if (pPlayer.isShiftKeyDown()) {
//            if (dropContents(itemstack, pPlayer)) {
//                this.playDropContentsSound(pPlayer);
//                pPlayer.awardStat(Stats.ITEM_USED.get(this));
//                return InteractionResultHolder.sidedSuccess(itemstack, pLevel.isClientSide());
//            } else {
//                return InteractionResultHolder.fail(itemstack);
//            }
//        }
//        return ar;

        pPlayer.playSound(SoundEvents.PLAYER_BURP, 1.0F, 1.0F);
        pPlayer.awardStat(Stats.ITEM_USED.get(this));
        return ItemUtils.startUsingInstantly(pLevel, pPlayer, pUsedHand);
    }

    public static ItemStack useFirst(ItemStack pStack, Player pPlayer) {
        List<ItemStack> listtag = readList(pStack);
        if (listtag == null) {
            return ItemStack.EMPTY;
        } else {
            ItemStack itemStack = ItemStack.EMPTY;
            if (pPlayer instanceof ServerPlayer) {

//                this.playRemoveOneSound(pPlayer);
//                removeOne(pStack).ifPresent((pp) -> {
//                   itemStack = pp;
//                });
                itemStack = shrinkOne(pStack).get();
                if (itemStack == null) {
                    itemStack = ItemStack.EMPTY;
                }
            }

            //pStack.removeTagKey(TAG_ITEMS);
            return itemStack;
        }
    }

    public static Optional<ItemStack> shrinkOne(ItemStack pStack) {
        List<ItemStack> listtag = readList(pStack);
        if (listtag == null) {
            return Optional.empty();
        } else {
            if (listtag.isEmpty()) {
                return Optional.empty();
            } else {
                int i = 0;
                ItemStack itemstack = listtag.get(0).copy();
                if (itemstack.getCount() == 1) {
                    listtag.remove(0);
                    writeList(pStack, listtag);
                } else {
                    itemstack.shrink(1);
                    listtag.remove(0);
                    writeList(pStack, listtag);
                    add(pStack, itemstack);
                }
                if (readList(pStack).isEmpty()) {
                    pStack.remove(ModDataComponents.PILULES);
                }
                itemstack.setCount(1);
                return Optional.of(itemstack);
            }
        }
    }

    public boolean isBarVisible(ItemStack pStack) {
        return getContentWeight(pStack) > 0;
    }

    public int getBarWidth(ItemStack pStack) {
        return Math.min(1 + 12 * getContentWeight(pStack) / MAX_WEIGHT, 13);
    }

    public int getBarColor(ItemStack pStack) {
        return BAR_COLOR;
    }

    private static int add(ItemStack pBundleStack, ItemStack pInsertedStack) {
        if (!pInsertedStack.isEmpty() && pInsertedStack.is(ItemTags.create(ResourceLocation.parse("jigsaw_pp:pilules"))) && pInsertedStack.getItem().canFitInsideContainerItems()) {
            List<ItemStack> listtag = readList(pBundleStack);
            if (listtag == null) {
                listtag = new ArrayList<>();
                writeList(pBundleStack, listtag);
            }

            int i = getContentWeight(pBundleStack);
            int j = getWeight(pInsertedStack);
            int k = Math.min(pInsertedStack.getCount(), (MAX_WEIGHT - i) / j);
            if (k == 0) {
                return 0;
            } else {
                Optional<ItemStack> optional = getMatchingItem(pInsertedStack, listtag);
                if (optional.isPresent()) {
                    ItemStack compoundtag1 = optional.get();
                    ItemStack itemstack = compoundtag1.copy();
                    itemstack.grow(k);
                    listtag.remove(compoundtag1);
                    listtag.add(0, itemstack);
                } else {
                    ItemStack itemstack1 = pInsertedStack.copyWithCount(k);
                    listtag.add(0, itemstack1);
                }
                writeList(pBundleStack, listtag);

                return k;
            }
        } else {
            return 0;
        }
    }

    private static Optional<ItemStack> getMatchingItem(ItemStack pStack, List<ItemStack> pList) {
        return pStack.is(Items.BUNDLE) ? Optional.empty() : pList.stream().filter((p_186350_) -> {
            return ItemStack.isSameItemSameComponents(p_186350_, pStack);
        }).findFirst();
    }

    private static int getWeight(ItemStack pStack) {
        if (pStack.is(Items.BUNDLE)) {
            return BUNDLE_IN_BUNDLE_WEIGHT + getContentWeight(pStack);
        } else {
            // 1.20.1: BlockEntityTag "Bees" list -> minecraft:bees component
            if ((pStack.is(Items.BEEHIVE) || pStack.is(Items.BEE_NEST)) && !pStack.getComponentsPatch().isEmpty()) {
                List<BeehiveBlockEntity.Occupant> bees = pStack.get(DataComponents.BEES);
                if (bees != null && !bees.isEmpty()) {
                    return MAX_WEIGHT;
                }
            }

//            float s = MAX_WEIGHT / pStack.getMaxStackSize();
//            if (s < 1){s = 1;}
//            return (int)s;
            return 1;
        }
    }

    public static int getContentWeight(ItemStack pStack) {
        return getContents(pStack).mapToInt((p_186356_) -> {
            return getWeight(p_186356_) * p_186356_.getCount();
        }).sum();
    }

    private static Optional<ItemStack> removeOne(ItemStack pStack) {
        List<ItemStack> listtag = readList(pStack);
        if (listtag == null) {
            return Optional.empty();
        } else {
            if (listtag.isEmpty()) {
                return Optional.empty();
            } else {
                int i = 0;
                ItemStack itemstack = listtag.get(0).copy();
                listtag.remove(0);
                writeList(pStack, listtag);
                if (listtag.isEmpty()) {
                    pStack.remove(ModDataComponents.PILULES);
                }

                return Optional.of(itemstack);
            }
        }
    }

    private static boolean dropContents(ItemStack pStack, Player pPlayer) {
        List<ItemStack> listtag = readList(pStack);
        if (listtag == null) {
            return false;
        } else {
            if (pPlayer instanceof ServerPlayer) {

                for(int i = 0; i < listtag.size(); ++i) {
                    ItemStack itemstack = listtag.get(i).copy();
                    pPlayer.drop(itemstack, true);
                }
            }

            pStack.remove(ModDataComponents.PILULES);
            return true;
        }
    }

    public static Stream<ItemStack> getContents(ItemStack pStack) {
        BundleContents contents = pStack.get(ModDataComponents.PILULES);
        if (contents == null) {
            return Stream.empty();
        } else {
            return contents.itemCopyStream();
        }
    }

    /*
     * 1.20.1 kept the contents as the list tag "jigsaw_pp:pilules" (absent key = no list). Since 1.20.5 it is the
     * jigsaw_pp:pilules component (absent component = no list). readList returns a mutable copy, or null when absent;
     * writeList stores a copy, like the old code writing ItemStack#save into the list.
     */
    @Nullable
    private static List<ItemStack> readList(ItemStack pStack) {
        BundleContents contents = pStack.get(ModDataComponents.PILULES);
        if (contents == null) {
            return null;
        }
        List<ItemStack> list = new ArrayList<>();
        contents.itemCopyStream().forEach(list::add);
        return list;
    }

    private static void writeList(ItemStack pStack, List<ItemStack> list) {
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack stack : list) {
            copy.add(stack.copy());
        }
        pStack.set(ModDataComponents.PILULES, new BundleContents(copy));
    }

    public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
        NonNullList<ItemStack> nonnulllist = NonNullList.create();
        getContents(pStack).forEach(nonnulllist::add);
        // 1.20.1 BundleTooltip(items, weight); the client draws it as the 1.20.1 bundle tooltip (full only at weight >= 64)
        return Optional.of(new PurgenBundleTooltip(nonnulllist, getContentWeight(pStack)));
    }

    /**
     * Allows items to add custom lines of information to the mouseover description.
     */
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("item.minecraft.bundle.fullness", getContentWeight(pStack), MAX_WEIGHT).withStyle(ChatFormatting.GRAY));
    }

    public void onDestroyed(ItemEntity pItemEntity) {
        ItemUtils.onContainerDestroyed(pItemEntity, getContents(pItemEntity.getItem()).toList());
    }

    private void playRemoveOneSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playDropContentsSound(Entity pEntity) {
        pEntity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + pEntity.level().getRandom().nextFloat() * 0.4F);
    }




    //Usage anim
    @Override
    public int getUseDuration(ItemStack itemstack, LivingEntity entity) {
        return 32;
    }
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.DRINK;
    }
    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) {
        this.stopUsing(pLivingEntity);
    }

    private void stopUsing(LivingEntity pUser) {
        pUser.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
    }

}
