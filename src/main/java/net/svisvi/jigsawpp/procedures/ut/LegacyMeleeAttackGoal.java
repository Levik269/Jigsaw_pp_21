package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.phys.Vec3;

/**
 * MeleeAttackGoal with the 1.20.1 attack check. 1.20.2 replaced the squared-distance reach
 * (getAttackReachSqr, overridden by several of the mod's mobs) by a hitbox intersection plus a line-of-sight check,
 * so the old overrides silently stopped working. Bodies below are 1.20.1 (checked against the 1.20.1 bytecode):
 * <pre>
 * checkAndPerformAttack(enemy, dist): if (dist <= getAttackReachSqr(enemy) && ticksUntilNextAttack <= 0) { reset; swing; doHurtTarget }
 * getAttackReachSqr(t) = mob.width * 2 * mob.width * 2 + t.width
 * dist = Mob#getPerceivedTargetDistanceSquareForMeleeAttack(t) = max(distSqr(t.getMeleeAttackReferencePosition()), distSqr(t.position()))
 * LivingEntity#getMeleeAttackReferencePosition() = position (+0.5 up when riding a camel, the only RiderShieldingMount)
 * </pre>
 * Path recalculation in tick() is the 1.21 one (it uses the plain squared distance instead of the perceived one).
 */
public class LegacyMeleeAttackGoal extends MeleeAttackGoal {
    public LegacyMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        this.checkAndPerformAttack(target, getPerceivedTargetDistanceSquareForMeleeAttack(this.mob, target));
    }

    protected void checkAndPerformAttack(LivingEntity pEnemy, double pDistToEnemySqr) {
        double d0 = this.getAttackReachSqr(pEnemy);
        if (pDistToEnemySqr <= d0 && this.isTimeToAttack()) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(pEnemy);
        }
    }

    protected double getAttackReachSqr(LivingEntity pAttackTarget) {
        return (double)(this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + pAttackTarget.getBbWidth());
    }

    public static double getPerceivedTargetDistanceSquareForMeleeAttack(PathfinderMob mob, LivingEntity target) {
        return Math.max(mob.distanceToSqr(getMeleeAttackReferencePosition(target)), mob.distanceToSqr(target.position()));
    }

    public static Vec3 getMeleeAttackReferencePosition(LivingEntity entity) {
        Entity vehicle = entity.getVehicle();
        if (vehicle instanceof Camel) {
            return entity.position().add(0.0D, 0.5D, 0.0D);
        }
        return entity.position();
    }
}
