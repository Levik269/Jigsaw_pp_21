
package net.svisvi.jigsawpp.particles;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.api.distmarker.Dist;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(ModParticleTypes.FLY.get(), FlyParticle::provider);
		event.registerSpriteSet(ModParticleTypes.POOP.get(), PoopParticle::provider);
		event.registerSpriteSet(ModParticleTypes.POOP_BUBBLE.get(), PoopBubbleParticle::provider);
		event.registerSpriteSet(ModParticleTypes.KEGA_BOOM.get(), KegaBoomParticle::provider);
		event.registerSpriteSet(ModParticleTypes.POOP_CLOUD.get(), PoopCloudParticle::provider);
		event.registerSpriteSet(ModParticleTypes.FART_CLOUD.get(), FartCloudParticle::provider);
		event.registerSpriteSet(ModParticleTypes.PIG_CLOUD.get(), PigCloudParticle::provider);
		event.registerSpriteSet(ModParticleTypes.PURGATIVE_CLOUD.get(), PurgativeCloudParticle::provider);
	}
}
