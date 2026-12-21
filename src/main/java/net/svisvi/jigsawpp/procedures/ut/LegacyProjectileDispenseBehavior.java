package net.svisvi.jigsawpp.procedures.ut;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * 1.20.1 net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior, removed in 1.20.5
 * (its replacement ProjectileDispenseBehavior only works for items implementing ProjectileItem).
 * Same body and numbers: power 1.1, uncertainty 6.0, sound level event 1002, stack shrinks by one.
 */
public abstract class LegacyProjectileDispenseBehavior extends DefaultDispenseItemBehavior {
    @Override
    public ItemStack execute(BlockSource pSource, ItemStack pStack) {
        Level level = pSource.level();
        Position position = DispenserBlock.getDispensePosition(pSource);
        Direction direction = pSource.state().getValue(DispenserBlock.FACING);
        Projectile projectile = this.getProjectile(level, position, pStack);
        projectile.shoot((double)direction.getStepX(), (double)((float)direction.getStepY() + 0.1F), (double)direction.getStepZ(), this.getPower(), this.getUncertainty());
        level.addFreshEntity(projectile);
        pStack.shrink(1);
        return pStack;
    }

    @Override
    protected void playSound(BlockSource pSource) {
        pSource.level().levelEvent(1002, pSource.pos(), 0);
    }

    protected abstract Projectile getProjectile(Level pLevel, Position pPosition, ItemStack pStack);

    protected float getUncertainty() {
        return 6.0F;
    }

    protected float getPower() {
        return 1.1F;
    }
}
