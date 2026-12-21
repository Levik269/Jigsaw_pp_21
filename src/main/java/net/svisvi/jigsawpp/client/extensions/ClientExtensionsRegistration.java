package net.svisvi.jigsawpp.client.extensions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.svisvi.jigsawpp.JigsawPpMod;

@EventBusSubscriber(modid = JigsawPpMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientExtensionsRegistration {

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof ClientExtensionsProvider<?> provider) {
                ((ClientExtensionsProvider<IClientItemExtensions>) provider).registerClientExtensions(ext -> event.registerItem(ext, item));
            }
        }
        for (MobEffect effect : BuiltInRegistries.MOB_EFFECT) {
            if (effect instanceof ClientExtensionsProvider<?> provider) {
                ((ClientExtensionsProvider<IClientMobEffectExtensions>) provider).registerClientExtensions(ext -> event.registerMobEffect(ext, effect));
            }
        }
        for (FluidType type : NeoForgeRegistries.FLUID_TYPES) {
            if (type instanceof ClientExtensionsProvider<?> provider) {
                ((ClientExtensionsProvider<IClientFluidTypeExtensions>) provider).registerClientExtensions(ext -> event.registerFluidType(ext, type));
            }
        }
    }
}
