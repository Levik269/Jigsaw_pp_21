package net.svisvi.jigsawpp.entity.projectile;

import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.core.registries.BuiltInRegistries;
import net.svisvi.jigsawpp.block.init.ModBlocks;
import net.svisvi.jigsawpp.entity.init.ModEntities;
import net.svisvi.jigsawpp.entity.tntpot.PrimedNuclearTeapot;
import net.svisvi.jigsawpp.entity.tntpot.PrimedTntPot;
import net.svisvi.jigsawpp.item.init.ModItems;

import java.util.Random;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class TeapotMissileEntity extends AbstractArrow implements ItemSupplier {

    public TeapotMissileEntity(EntityType<? extends TeapotMissileEntity> type, Level world) {
        super(type, world);
    }

    public TeapotMissileEntity(EntityType<? extends TeapotMissileEntity> type, double x, double y, double z, Level world) {
        super(type, x, y, z, world, new ItemStack(ModItems.BIG_TEAPOT.get()), null);
    }

    public TeapotMissileEntity(EntityType<? extends TeapotMissileEntity> type, LivingEntity entity, Level world) {
        super(type, entity, world, new ItemStack(ModItems.BIG_TEAPOT.get()), null);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        // 1.20.1: NetworkHooks.getEntitySpawningPacket(this) / vanilla packet; NeoForge 1.21 sends the extra spawn data itself
        return super.getAddEntityPacket(serverEntity);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ItemStack getItem() {
        return new ItemStack(ModBlocks.TEAPOT.get());
    }

    // 1.21: AbstractArrow keeps a pickup stack; same item that getPickupItem() returns
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.BIG_TEAPOT.get());
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.BIG_TEAPOT.get());
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        entity.setArrowCount(entity.getArrowCount() - 1);
    }

    @Override
    protected void onHitBlock(BlockHitResult pResult) {
        super.onHitBlock(pResult);
        PrimedTntPot primedtnt = new PrimedTntPot(this.level(), (double)this.getX() + 0.5, (double)this.getY(), (double)this.getZ() + 0.5, null);
        primedtnt.setFuse(0);
        this.level().addFreshEntity(primedtnt);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        super.onHitEntity(pResult);
        PrimedTntPot primedtnt = new PrimedTntPot(this.level(), (double)this.getX() + 0.5, (double)this.getY(), (double)this.getZ() + 0.5, null);
        primedtnt.setFuse(0);
        this.level().addFreshEntity(primedtnt);
        this.discard();
    }

    private static void spawnParticle(LevelAccessor level, Double x, Double y, Double z){
        Random rand = new Random();
        Double xd = x + rand.nextDouble(0.1, 0.6);
        Double yd = y + rand.nextDouble(0.1, 0.6);
        Double zd = z + rand.nextDouble(0.1, 0.6);
        level.addParticle(ParticleTypes.FLAME, xd, yd, zd, 0, 0, 0);
        level.addParticle(ParticleTypes.POOF, xd, yd, zd, 0, 0, 0);
    }
    @Override
    public void tick() {
        super.tick();
        for (int i = 0; i < 5; i++) {
            spawnParticle(this.level(), this.getX(), this.getY(), this.getZ());
            spawnParticle(this.level(), this.getX(), this.getY(), this.getZ());
            spawnParticle(this.level(), this.getX(), this.getY(), this.getZ());
            spawnParticle(this.level(), this.getX(), this.getY(), this.getZ());
        }
    }

    public static TeapotMissileEntity shoot(Level world, LivingEntity entity, Random random, float power, double damage, int knockback) {
        TeapotMissileEntity entityarrow = new TeapotMissileEntity(ModEntities.TEAPOT_MISSILE_ENTITY.get(), entity, world);
        entityarrow.shoot(entity.getViewVector(1).x, entity.getViewVector(1).y, entity.getViewVector(1).z, power * 2, 0);
        entityarrow.setSilent(true);
        entityarrow.setCritArrow(false);
        entityarrow.setBaseDamage(damage);
        entityarrow.setKnockback(knockback);
        world.addFreshEntity(entityarrow);
        world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.ghast.shoot")), SoundSource.PLAYERS, 1, 1f / (random.nextFloat() * 0.5f + 1) + (power / 2));
        return entityarrow;
    }

    public static TeapotMissileEntity shoot(LivingEntity entity, LivingEntity target) {
        TeapotMissileEntity entityarrow = new TeapotMissileEntity(ModEntities.TEAPOT_MISSILE_ENTITY.get(), entity, entity.level());
        double dx = target.getX() - entity.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1;
        double dz = target.getZ() - entity.getZ();
        entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * 0.2F, dz, 0.5f * 2, 12.0F);
        entityarrow.setSilent(true);
        entityarrow.setBaseDamage(1);
        entityarrow.setKnockback(1);
        entityarrow.setCritArrow(false);
        entity.level().addFreshEntity(entityarrow);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("entity.ghast.shoot")), SoundSource.PLAYERS, 1, 1f / (new Random().nextFloat() * 0.5f + 1));
        return entityarrow;
    }


    // 1.20.1 AbstractArrow#setKnockback: removed in 1.21 (knockback now only comes from the weapon's enchantments).
    // Kept per projectile with the 1.20.1 formula from AbstractArrow#onHitEntity; like before it is not saved.
    private int knockback;

    public void setKnockback(int knockback) {
        this.knockback = knockback;
    }

    @Override
    protected void doKnockback(LivingEntity entity, DamageSource damageSource) {
        if (this.knockback > 0) {
            double d0 = Math.max(0.0D, 1.0D - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 vec3 = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale((double)this.knockback * 0.6D * d0);
            if (vec3.lengthSqr() > 0.0D) {
                entity.push(vec3.x, 0.1D, vec3.z);
            }
        }
    }
}
