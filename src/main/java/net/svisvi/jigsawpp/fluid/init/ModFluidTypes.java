package net.svisvi.jigsawpp.fluid.init;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.bus.api.IEventBus;
import net.svisvi.jigsawpp.fluid.fat.FatFluidType;
import net.svisvi.jigsawpp.fluid.ponos.PonosFluidType;
import net.svisvi.jigsawpp.JigsawPpMod;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Vector3f;

public class ModFluidTypes {

//    public static final ResourceLocation WATER_STILL_RL = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "block/drist_ponos_still");
//    public static final ResourceLocation WATER_FLOWING_RL = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "block/drist_ponos_flow");
//    public static final ResourceLocation PONOS_OVERLAY_RL = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "block/water_overlay");
    public static final DeferredRegister<FluidType> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, JigsawPpMod.MODID);
    public static final DeferredHolder<FluidType, FluidType> PONOS_TYPE = REGISTRY.register("ponos", () -> new PonosFluidType());
    public static final DeferredHolder<FluidType, FluidType> FAT_TYPE = REGISTRY.register("fat", () -> new FatFluidType());
}


//    public static final DeferredHolder<FluidType, FluidType> PONOS_TYPE = ponos_register("ponos",
//            FluidType.Properties.create().lightLevel(5).density(10).viscosity(10).sound(SoundAction.get("drink"),
//                            SoundEvents.ROOTED_DIRT_HIT).fallDistanceModifier(0F).canExtinguish(false).supportsBoating(true).canHydrate(true).motionScale(-0.014D).temperature(400).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
//                    .sound(SoundActions.BUCKET_EMPTY, BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.cow.milk"))).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));
    //public static final DeferredHolder<FluidType, FluidType> PONOS_TYPE = REGISTRY.register("ponos", () -> new PonosFluidType());

//    private static DeferredHolder<FluidType, FluidType> ponos_register(String name, FluidType.Properties properties) {
//        return REGISTRY.register(name, () -> new PonosFluidType(WATER_STILL_RL, WATER_FLOWING_RL, PONOS_OVERLAY_RL,
//                0xFFFFFF, new Vector3f(98f / 255f, 42f / 255f, 15f / 255f), properties));
//    }

//    public  static void register(IEventBus Bus ) {
//        REGISTRY.register(Bus);
//    }


