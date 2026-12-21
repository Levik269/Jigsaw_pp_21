package net.svisvi.jigsawpp.fluid.init;

import net.neoforged.fml.common.EventBusSubscriber;
import net.svisvi.jigsawpp.fluid.fat.FatFluid;
import net.svisvi.jigsawpp.fluid.ponos.PonosFluid;
import net.svisvi.jigsawpp.JigsawPpMod;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;

public class ModFluids {
    public static final DeferredRegister<Fluid> REGISTRY = DeferredRegister.create(Registries.FLUID, JigsawPpMod.MODID);
    public static final DeferredHolder<Fluid, FlowingFluid> PONOS = REGISTRY.register("ponos", () -> new PonosFluid.Source());
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_PONOS = REGISTRY.register("flowing_ponos", () -> new PonosFluid.Flowing());
    public static final DeferredHolder<Fluid, FlowingFluid> FAT = REGISTRY.register("fat", () -> new FatFluid.Source());
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_FAT = REGISTRY.register("flowing_fat", () -> new FatFluid.Flowing());

    @EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientSideHandler {
        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            ItemBlockRenderTypes.setRenderLayer(PONOS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(FLOWING_PONOS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(FAT.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(FLOWING_FAT.get(), RenderType.translucent());
        }
    }
}

