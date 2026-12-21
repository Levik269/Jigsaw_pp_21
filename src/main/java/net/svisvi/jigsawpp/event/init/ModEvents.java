package net.svisvi.jigsawpp.event.init;

import net.neoforged.fml.common.EventBusSubscriber;
import com.google.common.eventbus.Subscribe;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.entity.beaver_zombie.beaver_zombie_spawner.BeaverZombieSpawner;
import net.svisvi.jigsawpp.entity.blabbit.BlabbitEntity;
import net.svisvi.jigsawpp.entity.gentleman.GentleManWatchingEntity;
import net.svisvi.jigsawpp.entity.init.ModEntities;
import net.svisvi.jigsawpp.entity.stone_beaver.StoneBeaverEntity;

@EventBusSubscriber(modid = JigsawPpMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
//    @SubscribeEvent
//    public static void entityAttributeEvent(EntityAttributeCreationEvent event){
//        event.put(ModEntities.MOSS_ELEPHANT.get(), MossElephantEntity.createAttributes());
//    }
    @SubscribeEvent
    public static void entitySpawnRestriction(RegisterSpawnPlacementsEvent event){ // 1.20.1 SpawnPlacementRegisterEvent
        event.register(ModEntities.MOSS_ELEPHANT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(ModEntities.BLABBIT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlabbitEntity::init, RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(ModEntities.STONE_BEAVER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                StoneBeaverEntity::init, RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(ModEntities.ZOMBIE_BEAVER_SPAWNER.get(),SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BeaverZombieSpawner::init, RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(ModEntities.GENTLEMAN_WATCHING.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GentleManWatchingEntity::init, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        
    }


}
