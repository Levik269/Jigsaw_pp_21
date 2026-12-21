package net.svisvi.jigsawpp.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.networking.ClientPacketHandlers;

public record FluidSyncS2CPacket(FluidStack fluidStack, BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FluidSyncS2CPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "fluid_sync"));

    // The tank may be empty: optional codec writes an empty stack instead of failing.
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            FluidStack.OPTIONAL_STREAM_CODEC, FluidSyncS2CPacket::fluidStack,
            BlockPos.STREAM_CODEC, FluidSyncS2CPacket::pos,
            FluidSyncS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FluidSyncS2CPacket packet, IPayloadContext context) {
        // runs on the main thread (default HandlerThread.MAIN); client classes are only touched inside the lambda
        context.enqueueWork(() -> ClientPacketHandlers.handleFluidSync(packet));
    }
}
