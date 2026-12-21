package net.svisvi.jigsawpp.networking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.networking.packet.FluidSyncS2CPacket;
import net.svisvi.jigsawpp.networking.packet.SyncRocketDataPacket;

/**
 * 1.20.1 used a SimpleChannel "jigsaw_pp:messages" (protocol "1.0", any version accepted on both sides).
 * Since NeoForge 20.4 packets are CustomPacketPayloads registered in RegisterPayloadHandlersEvent.
 * The channel accepted any remote version, so the payloads are registered as optional.
 */
@EventBusSubscriber(modid = JigsawPpMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModMessages {

    public static void register() {
        // Registration happens in RegisterPayloadHandlersEvent (see onRegisterPayloads).
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar net = event.registrar("1.0").optional();

        net.playToClient(FluidSyncS2CPacket.TYPE, FluidSyncS2CPacket.STREAM_CODEC, FluidSyncS2CPacket::handle);

//        net.messageBuilder(PurgenEnvironmentPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
//                .decoder(PurgenEnvironmentPacket::new)
//                .encoder(PurgenEnvironmentPacket::toBytes)
//                .consumerMainThread(PurgenEnvironmentPacket::handle)
//                .add();

        net.playToClient(SyncRocketDataPacket.TYPE, SyncRocketDataPacket.STREAM_CODEC, SyncRocketDataPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToClients(CustomPacketPayload message) {
        PacketDistributor.sendToAllPlayers(message);
    }

    public static void sendToTrackingEntity(CustomPacketPayload message, Entity entity) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, message);
    }
}
