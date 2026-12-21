package net.svisvi.jigsawpp.networking;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.svisvi.jigsawpp.block.entity.PurgenFactoryBlockEntity;
import net.svisvi.jigsawpp.client.screen.purgen_factory.PurgenFactoryMenu;
import net.svisvi.jigsawpp.entity.rocket.RocketEntity;
import net.svisvi.jigsawpp.networking.packet.FluidSyncS2CPacket;
import net.svisvi.jigsawpp.networking.packet.SyncRocketDataPacket;

/** Client-side bodies of the S2C packets (moved out of the packet classes so a dedicated server never loads Minecraft). */
@OnlyIn(Dist.CLIENT)
public class ClientPacketHandlers {

    public static void handleFluidSync(FluidSyncS2CPacket packet) {
        if(Minecraft.getInstance().level.getBlockEntity(packet.pos()) instanceof PurgenFactoryBlockEntity blockEntity) {
            blockEntity.setFluid(packet.fluidStack());

            if(Minecraft.getInstance().player.containerMenu instanceof PurgenFactoryMenu menu &&
                    menu.getBlockEntity().getBlockPos().equals(packet.pos())) {
                menu.setFluid(packet.fluidStack());
            }
        }
    }

    public static void handleSyncRocketData(SyncRocketDataPacket packet) {
        // Client-side handling
        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(packet.entityId());
            if (entity instanceof RocketEntity rocket) {
                rocket.getPersistentData().merge(packet.data());
            }
        }
    }
}
