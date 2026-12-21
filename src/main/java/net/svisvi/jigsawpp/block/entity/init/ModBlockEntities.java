package net.svisvi.jigsawpp.block.entity.init;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.entity.FactoryHeaterBlockEntity;
import net.svisvi.jigsawpp.block.entity.LeninBustBlockEntity;
import net.svisvi.jigsawpp.block.entity.PurgenFactoryBlockEntity;
import net.svisvi.jigsawpp.block.init.ModBlocks;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, JigsawPpMod.MODID);
    //public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FACTORY_HEATER_BLOCK = register("factory_heater", ModBlocks.FACTORY_HEATER, FactoryHeaterBlockEntity::new);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PurgenFactoryBlockEntity>> PURGEN_FACTORY_BE = REGISTRY.register("purgen_factory_be", () ->
            BlockEntityType.Builder.of(PurgenFactoryBlockEntity::new,
                    ModBlocks.PURGEN_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeninBustBlockEntity>> LENIN_BUST_BE = REGISTRY.register("lenin_bust_be", () ->
            BlockEntityType.Builder.of(LeninBustBlockEntity::new,
                    ModBlocks.LENIN_BUST.get()).build(null));


    public static void register(IEventBus eventBus){
        REGISTRY.register(eventBus);
    }
}

