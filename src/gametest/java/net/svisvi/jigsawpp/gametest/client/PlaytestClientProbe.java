package net.svisvi.jigsawpp.gametest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.effect.init.ModEffects;
import net.svisvi.jigsawpp.fluid.init.ModFluidTypes;

import java.io.File;

/**
 * Client check for the playtest reports, only when run/jigsaw_probe.txt exists (runClientTest):
 * the player is put into a fat pool (logs whether the client survives, screenshot of the fog),
 * then gets the poop effect (screenshot of the overlay), then the client closes.
 * Screenshots are the game's own frame (run/screenshots), never the desktop.
 */
@EventBusSubscriber(modid = JigsawPpMod.MODID, value = Dist.CLIENT)
public class PlaytestClientProbe {
    private static int ticks = -1;
    private static boolean swam;

    private static boolean active() {
        return new File(Minecraft.getInstance().gameDirectory, "jigsaw_probe.txt").exists();
    }

    private static void onServer(java.util.function.Consumer<ServerPlayer> action) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), c -> JigsawPpMod.LOGGER.info("[probe] screenshot {}: {}", name, c.getString()));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
        if (ticks < 0) {
            if (!active()) return;
            ticks = 0;
        }
        ticks++;
        if (mc.player.isSwimming()) swam = true;
        switch (ticks) {
            case 60 -> onServer(sp -> {
                sp.setGameMode(GameType.SURVIVAL);
                sp.getAbilities().flying = false;
                sp.onUpdateAbilities();
                ServerLevel level = sp.serverLevel();
                BlockPos base = sp.blockPosition().above(40);
                // 9x9 glass basin, 3 deep, flowing fat (does not harden, unlike source blocks)
                net.minecraft.world.level.block.state.BlockState flowing = net.svisvi.jigsawpp.fluid.init.ModFluids.FLOWING_FAT.get()
                        .defaultFluidState().setValue(net.minecraft.world.level.material.FlowingFluid.LEVEL, 7).createLegacyBlock();
                for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                    level.setBlock(base.offset(x, -1, z), Blocks.GLASS.defaultBlockState(), 3);
                    for (int y = 0; y <= 2; y++) level.setBlock(base.offset(x, y, z),
                            Math.abs(x) == 5 || Math.abs(z) == 5 ? Blocks.GLASS.defaultBlockState() : flowing, 2);
                    for (int y = 3; y <= 14; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
                sp.teleportTo(base.getX() + 0.5, base.getY() + 12, base.getZ() + 0.5);
                JigsawPpMod.LOGGER.info("[probe] fat: player dropped from 12 blocks into flowing fat at {}: {}", base, level.getBlockState(base));
            });
            case 85 -> JigsawPpMod.LOGGER.info("[probe] fat: after the fall, inFat={} eyeInFat={} health {}", mc.player.isInFluidType(),
                    mc.player.isEyeInFluidType(ModFluidTypes.FAT_TYPE.get()), mc.player.getHealth());
            case 90 -> shot("probe_fat");
            case 95 -> { mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
            case 130 -> { mc.options.keyShift.setDown(true); }
            case 150 -> { mc.options.keyShift.setDown(false); mc.options.keyJump.setDown(true); }
            case 200 -> {
                mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); mc.options.keyJump.setDown(false);
                JigsawPpMod.LOGGER.info("[probe] fat: after swim/sneak/jump, swimming seen {}, health {}, inFat {}", swam, mc.player.getHealth(), mc.player.isInFluidType());
            }
            case 220 -> onServer(sp -> {
                sp.setGameMode(GameType.CREATIVE);
                sp.teleportTo(sp.getX(), sp.getY() + 30, sp.getZ());
                sp.getAbilities().flying = true;
                sp.onUpdateAbilities();
                sp.addEffect(new MobEffectInstance(ModEffects.POOP, 600, 0));
                JigsawPpMod.LOGGER.info("[probe] poop effect given");
            });
            case 250 -> shot("probe_poop_overlay");
            case 270 -> {
                JigsawPpMod.LOGGER.info("[probe] done, closing the client");
                mc.stop();
            }
            default -> {}
        }
    }
}
