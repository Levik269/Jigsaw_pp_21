package net.svisvi.jigsawpp.datagen.loot;
import net.minecraft.core.HolderLookup;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.svisvi.jigsawpp.block.crops.Beaweed;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.item.init.ModItems;

import java.util.Set;

public class ModBlocksLootTables extends BlockLootSubProvider {
    // 1.20.1 had a no-arg constructor; 1.21 loot providers need the registries (the class is not wired to a data generator, as before)
    public ModBlocksLootTables(HolderLookup.Provider registries){super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);}
    @Override
    protected void generate(){

        LootItemCondition.Builder lootitembuilder = LootItemBlockStatePropertyCondition
                .hasBlockStateProperties(ModBlocks.BEAWEED.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(Beaweed.AGE,5));
        this.add(ModBlocks.BEAWEED.get(),createCropDrops(ModBlocks.BEAWEED.get(), ModItems.BEAWEED_SEEDS.get(),ModItems.BEAWEED_SEEDS.get(),lootitembuilder));
    }
}
