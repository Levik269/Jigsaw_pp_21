package net.svisvi.jigsawpp.item.gas_bottle;

import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.svisvi.jigsawpp.item.init.ModItems;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class GasBottleDispenserExtension {

    private static final DispenseItemBehavior GAS_BOTTLE_DISPENSE_BEHAVIOR = new OptionalDispenseItemBehavior() {
        private final DefaultDispenseItemBehavior defaultBehavior = new DefaultDispenseItemBehavior();

        // 1.20.1 DispenserBlockEntity#addItem: first empty slot, -1 when none (1.21 insertItem also merges stacks)
        private static int addItem(net.minecraft.world.level.block.entity.DispenserBlockEntity dispenser, ItemStack pStack) {
            for (int i = 0; i < dispenser.getContainerSize(); ++i) {
                if (dispenser.getItem(i).isEmpty()) {
                    dispenser.setItem(i, pStack);
                    return i;
                }
            }
            return -1;
        }

        private ItemStack takeGasBottle(BlockSource source, ItemStack inputStack, ItemStack outputStack) {
            inputStack.shrink(1); // Consume 1 gas bottle
            if (inputStack.isEmpty()) {
                source.level().gameEvent(null, GameEvent.FLUID_PICKUP, source.pos());
                return outputStack.copy(); // Return glass bottle if stack is now empty
            } else {
                // Try to add the glass bottle to the dispenser
                if (addItem(source.blockEntity(), outputStack.copy()) < 0) {
                    this.defaultBehavior.dispense(source, outputStack.copy()); // Drop if no space
                }
                return inputStack; // Return remaining gas bottles
            }
        }

        @Override
        public ItemStack execute(BlockSource source, ItemStack stack) {
            this.setSuccess(false);
            Level level = source.level();
            BlockPos blockpos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

            if (level.isEmptyBlock(blockpos) && stack.getItem() instanceof AbstractGasBottleItem bottle) {
                bottle.emptyContents(null, level, blockpos, null, null);
                this.setSuccess(true);
                return this.takeGasBottle(source, stack, new ItemStack(bottle.getUsedItem()));
            }
            return stack;
        }

        @Override
        protected void playSound(BlockSource source) {
            source.level().levelEvent(1018, source.pos(), 0);
        }
    };

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(ModItems.POOP_BOTTLE.get(), GAS_BOTTLE_DISPENSE_BEHAVIOR);
            DispenserBlock.registerBehavior(ModItems.FART_BOTTLE.get(), GAS_BOTTLE_DISPENSE_BEHAVIOR);
        });
    }
}