package net.svisvi.jigsawpp.networking.packet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.networking.ClientPacketHandlers;

public record SyncRocketDataPacket(int entityId, CompoundTag data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncRocketDataPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "sync_rocket_data"));

    // FriendlyByteBuf#readNbt in 1.20.1 used the same 2 MiB accounter as ByteBufCodecs.COMPOUND_TAG
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncRocketDataPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncRocketDataPacket::entityId,
            ByteBufCodecs.COMPOUND_TAG, SyncRocketDataPacket::data,
            SyncRocketDataPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncRocketDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.handleSyncRocketData(packet));
    }
}
