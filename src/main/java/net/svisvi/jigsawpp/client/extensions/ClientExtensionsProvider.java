package net.svisvi.jigsawpp.client.extensions;

import java.util.function.Consumer;

/**
 * 1.20.1 Forge called Item/MobEffect/FluidType#initializeClient(Consumer) to collect client extensions.
 * NeoForge 1.21 registers them in RegisterClientExtensionsEvent (initializeClient is deprecated for removal).
 * The mod's classes keep the old method body under {@link #registerClientExtensions}; {@link ClientExtensionsRegistration}
 * feeds what they produce into the event. T is IClientItemExtensions, IClientMobEffectExtensions or IClientFluidTypeExtensions.
 */
public interface ClientExtensionsProvider<T> {
    void registerClientExtensions(Consumer<T> consumer);
}
