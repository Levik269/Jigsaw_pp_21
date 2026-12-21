package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.svisvi.jigsawpp.entity.beaver_zombie.BeaverZombieEntity;

/**
 * 1.20.1 placed a passenger at  vehicle.y + vehicle.getPassengersRidingOffset() + passenger.getMyRidingOffset().
 * 1.20.2 replaced both with attachment points: passenger.y = vehicle.y + attachment.y - passenger.getVehicleAttachmentPoint(vehicle).y.
 * The mod's vehicles return {@link #attachment} so their passengers sit where they did in 1.20.1.
 */
public class LegacyRiding {

    /**
     * 1.20.1 Entity#getMyRidingOffset for the passengers that overrode it in vanilla 1.20.1 and in this mod;
     * every other entity returned 0.
     */
    public static double myRidingOffset(Entity passenger) {
        if (passenger instanceof Player) return -0.35D;
        if (passenger instanceof AbstractSkeleton) return -0.6D;
        if (passenger instanceof Zombie zombie) return zombie.isBaby() ? 0.0D : -0.45D;
        if (passenger instanceof Endermite || passenger instanceof Silverfish) return 0.1D;
        if (passenger instanceof BeaverZombieEntity beaverZombie) return beaverZombie.getMyRidingOffset();
        return 0.0D;
    }

    public static Vec3 attachment(Entity vehicle, Entity passenger, double passengersRidingOffset) {
        Vec3 v = passenger.getVehicleAttachmentPoint(vehicle);
        return new Vec3(v.x, passengersRidingOffset + myRidingOffset(passenger) + v.y, v.z);
    }

    /** 1.20.1 Entity#getPassengersRidingOffset: dimensions.height * 0.75 */
    public static double defaultPassengersRidingOffset(Entity vehicle) {
        return (double) vehicle.getBbHeight() * 0.75D;
    }
}
