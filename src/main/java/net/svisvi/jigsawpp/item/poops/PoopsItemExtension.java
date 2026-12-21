package net.svisvi.jigsawpp.item.poops;

import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.Util;
import net.minecraft.core.Position;
import net.svisvi.jigsawpp.procedures.ut.LegacyProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.svisvi.jigsawpp.entity.init.ModEntities;
import net.svisvi.jigsawpp.entity.projectile.DristTntStickProjectile;
import net.svisvi.jigsawpp.entity.projectile.PoopisEntity;
import net.svisvi.jigsawpp.entity.projectile.PoopsEntity;
import net.svisvi.jigsawpp.entity.projectile.ThrownSweetBreadProjectile;
import net.svisvi.jigsawpp.item.init.ModItems;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class PoopsItemExtension {
    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModItems.POOPS.get(), new LegacyProjectileDispenseBehavior() {
            protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
                PoopsEntity arrow = new PoopsEntity(ModEntities.POOPS.get(), pos.x(), pos.y(), pos.z(), level);
                arrow.pickup = AbstractArrow.Pickup.ALLOWED;
                return arrow;
            }
        }));

    }
}
