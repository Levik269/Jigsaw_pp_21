
/*
 *	MCreator note: This file will be RAPED on each build.
 */
package net.svisvi.jigsawpp.item.init;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.ComposterBlock;
import net.svisvi.jigsawpp.item.init.ModItems;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class ModCompostableItems {
	@SubscribeEvent
	public static void addComposterItems(FMLCommonSetupEvent event) {
		ComposterBlock.COMPOSTABLES.put(ModItems.BEAWEED_DUST.get(), 0.1f);
		ComposterBlock.COMPOSTABLES.put(ModItems.BEAWEED_BLOCK.get(), 0.85f);
		ComposterBlock.COMPOSTABLES.put(ModItems.SWEET_BREAD.get(), 0.1f);
		ComposterBlock.COMPOSTABLES.put(ModItems.SHIT_BLOCK.get(), 0.4f);
	}
}

