package net.svisvi.jigsawpp.entity.plunger;
import net.minecraft.world.item.enchantment.Enchantments;
import net.svisvi.jigsawpp.procedures.ut.EnchantmentLookup;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.svisvi.jigsawpp.entity.init.ModEntities;
import net.svisvi.jigsawpp.item.init.ModItems;

public class ThrownPlungerEntity extends AbstractArrow {
    private static final EntityDataAccessor<Byte> ID_LOYALTY;
    private static final EntityDataAccessor<Boolean> ID_FOIL;
    private ItemStack tridentItem;
    private boolean dealtDamage;
    public int clientSideReturnTridentTickCount;

    public ThrownPlungerEntity(EntityType<? extends ThrownPlungerEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.tridentItem = new ItemStack(ModItems.PLUNGER.get());
    }

    public ThrownPlungerEntity(Level pLevel, LivingEntity pShooter, ItemStack pStack) {
        super(ModEntities.THROWN_PLUNGER.get(), pShooter, pLevel, pStack, null);
        this.tridentItem = new ItemStack(ModItems.PLUNGER.get());
        this.tridentItem = pStack.copy();
        this.entityData.set(ID_LOYALTY, (byte)EnchantmentLookup.getLevel(pStack, Enchantments.LOYALTY)); // 1.20.1 EnchantmentHelper.getLoyalty
        this.entityData.set(ID_FOIL, pStack.hasFoil());
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_LOYALTY, (byte)0);
        builder.define(ID_FOIL, false);
    }

    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        Entity $$0 = this.getOwner();
        int $$1 = (Byte)this.entityData.get(ID_LOYALTY);
        if ($$1 > 0 && (this.dealtDamage || this.isNoPhysics()) && $$0 != null) {
            if (!this.isAcceptibleReturnOwner()) {
                if (!this.level().isClientSide && this.pickup == Pickup.ALLOWED) {
                    this.spawnAtLocation(this.getPickupItem(), 0.1F);
                }

                this.discard();
            } else {
                this.setNoPhysics(true);
                Vec3 $$2 = $$0.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + $$2.y * 0.015 * (double)$$1, this.getZ());
                if (this.level().isClientSide) {
                    this.yOld = this.getY();
                }

                double $$3 = 0.05 * (double)$$1;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add($$2.normalize().scale($$3)));
                if (this.clientSideReturnTridentTickCount == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }

                ++this.clientSideReturnTridentTickCount;
            }
        }

        super.tick();
    }

    private boolean isAcceptibleReturnOwner() {
        Entity $$0 = this.getOwner();
        if ($$0 != null && $$0.isAlive()) {
            return !($$0 instanceof ServerPlayer) || !$$0.isSpectator();
        } else {
            return false;
        }
    }

    protected ItemStack getPickupItem() {
        return this.tridentItem.copy();
    }

    // 1.21: AbstractArrow keeps a pickup stack; the plunger itself, like the tridentItem default above
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.PLUNGER.get());
    }

    public boolean isFoil() {
        return (Boolean)this.entityData.get(ID_FOIL);
    }

    @Nullable
    protected EntityHitResult findHitEntity(Vec3 pStartVec, Vec3 pEndVec) {
        return this.dealtDamage ? null : super.findHitEntity(pStartVec, pEndVec);
    }

    protected void onHitEntity(EntityHitResult pResult) {
        Entity $$1 = pResult.getEntity();
        float $$2 = 5.0F;
        Entity $$4 = this.getOwner();
        DamageSource $$5 = this.damageSources().trident(this, (Entity)($$4 == null ? this : $$4));
        // 1.20.1: += EnchantmentHelper.getDamageBonus(item, mobType); since 1.21 enchantment damage is data-driven (modifyDamage)
        if ($$1 instanceof LivingEntity $$3 && this.level() instanceof ServerLevel serverLevel) {
            $$2 = EnchantmentHelper.modifyDamage(serverLevel, this.tridentItem, $$3, $$5, $$2);
        }

        this.dealtDamage = true;
        SoundEvent $$6 = SoundEvents.TRIDENT_HIT;
        if ($$1.hurt($$5, $$2)) {
            if ($$1.getType() == EntityType.ENDERMAN) {
                return;
            }

            if ($$1 instanceof LivingEntity) {
                LivingEntity $$7 = (LivingEntity)$$1;
                if ($$4 instanceof LivingEntity && this.level() instanceof ServerLevel serverLevel) {
                    // 1.20.1 doPostHurtEffects + doPostDamageEffects -> one data-driven post-attack pass in 1.21
                    EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, $$7, $$5, this.tridentItem);
                }

                this.doPostHurtEffects($$7);
            }
        }

        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        float $$8 = 1.0F;
        if (this.level() instanceof ServerLevel && this.level().isThundering() && this.isChanneling()) {
            BlockPos $$9 = $$1.blockPosition();
            if (this.level().canSeeSky($$9)) {
                LightningBolt $$10 = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level());
                if ($$10 != null) {
                    $$10.moveTo(Vec3.atBottomCenterOf($$9));
                    $$10.setCause($$4 instanceof ServerPlayer ? (ServerPlayer)$$4 : null);
                    this.level().addFreshEntity($$10);
                    $$6 = SoundEvents.TRIDENT_THUNDER.value();
                    $$8 = 5.0F;
                }
            }
        }

        this.playSound($$6, $$8, 1.0F);
    }

    public boolean isChanneling() {
        return EnchantmentLookup.getLevel(this.tridentItem, Enchantments.CHANNELING) > 0; // 1.20.1 EnchantmentHelper.hasChanneling
    }

    protected boolean tryPickup(Player pPlayer) {
        return super.tryPickup(pPlayer) || this.isNoPhysics() && this.ownedBy(pPlayer) && pPlayer.getInventory().add(this.getPickupItem());
    }

    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    public void playerTouch(Player pEntity) {
        if (this.ownedBy(pEntity) || this.getOwner() == null) {
            super.playerTouch(pEntity);
        }

    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("Trident", 10)) {
            this.tridentItem = ItemStack.parseOptional(this.registryAccess(), pCompound.getCompound("Trident"));
        }

        this.dealtDamage = pCompound.getBoolean("DealtDamage");
        this.entityData.set(ID_LOYALTY, (byte)EnchantmentLookup.getLevel(this.tridentItem, Enchantments.LOYALTY));
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.put("Trident", this.tridentItem.saveOptional(this.registryAccess()));
        pCompound.putBoolean("DealtDamage", this.dealtDamage);
    }

    public void tickDespawn() {
        int $$0 = (Byte)this.entityData.get(ID_LOYALTY);
        if (this.pickup != Pickup.ALLOWED || $$0 <= 0) {
            super.tickDespawn();
        }

    }

    protected float getWaterInertia() {
        return 0.99F;
    }

    public boolean shouldRender(double pX, double pY, double pZ) {
        return true;
    }

    static {
        ID_LOYALTY = SynchedEntityData.defineId(ThrownPlungerEntity.class, EntityDataSerializers.BYTE);
        ID_FOIL = SynchedEntityData.defineId(ThrownPlungerEntity.class, EntityDataSerializers.BOOLEAN);
    }
}