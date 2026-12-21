
/*
 *    Jigsawus note: This file is cursed and will be abolished
 */
package net.svisvi.jigsawpp.particles;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;

import net.svisvi.jigsawpp.JigsawPpMod;

public class ModParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, JigsawPpMod.MODID);
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FLY = REGISTRY.register("fly", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> POOP = REGISTRY.register("poop", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> POOP_BUBBLE = REGISTRY.register("poop_bubble", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> KEGA_BOOM = REGISTRY.register("kega_boom", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> POOP_CLOUD = REGISTRY.register("poop_cloud", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FART_CLOUD = REGISTRY.register("fart_cloud", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PIG_CLOUD = REGISTRY.register("pig_cloud", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PURGATIVE_CLOUD = REGISTRY.register("purgative_cloud", () -> new SimpleParticleType(false));
}
