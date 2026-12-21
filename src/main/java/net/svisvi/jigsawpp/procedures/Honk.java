package net.svisvi.jigsawpp.procedures;

import net.svisvi.jigsawpp.init.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.registries.BuiltInRegistries;

//LEGACY AND PAJEETY CODE! DO NOT INVESTIGATE!
public class Honk {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (entity == null)
            return;

        // Only execute logic on the server side
        if (!world.isClientSide()) {
            boolean enable = false;
            if (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) < 120) {
                itemstack.set(ModDataComponents.PENIS, (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) + 1));
            }

            if (!entity.isShiftKeyDown()) {
                itemstack.set(ModDataComponents.SUS, (false));
            } else if (itemstack.getOrDefault(ModDataComponents.PENIS, 0.0D) >= 60
                    && !itemstack.getOrDefault(ModDataComponents.SUS, false)
                    && entity.isShiftKeyDown()) {

                // Play sound only once (server will broadcast to clients)
                Level level = (Level) world;
                level.playSound(null, BlockPos.containing(x, y, z),
                        BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("jigsaw_pp:clown_horn")),
                        SoundSource.PLAYERS, 1, 1);

                itemstack.set(ModDataComponents.SUS, (true));
                if (entity instanceof Player _player)
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 60);
                itemstack.set(ModDataComponents.PENIS, 0.0D);
            }
        }
    }
}