package com.crownfall.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A glowing, gravity-free magic projectile used by the Crownfall mobs and bosses. */
public abstract class GlowProjectile extends Projectile {
    protected int life;
    protected float damage = 4.0f;
    protected int maxLife = 100;

    protected GlowProjectile(EntityType<? extends GlowProjectile> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public void setup(LivingEntity owner, Vec3 from, Vec3 velocity, float damage) {
        this.setOwner(owner);
        this.moveTo(from.x, from.y, from.z, 0, 0);
        this.setDeltaMovement(velocity);
        this.damage = damage;
        ProjectileUtil.rotateTowardsMovement(this, 1.0f);
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    protected abstract ParticleOptions trailParticle();

    @Override
    public void tick() {
        super.tick();
        if (++life > maxLife) {
            if (!level().isClientSide) discard();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
        }
        if (this.isRemoved()) return;
        Vec3 v = getDeltaMovement();
        this.setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.5f);
        if (level().isClientSide) {
            level().addParticle(trailParticle(), getX(), getY() + getBbHeight() * 0.5, getZ(), -v.x * 0.1, -v.y * 0.1, -v.z * 0.1);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) return false;
        return !(target instanceof Enemy) && !(target instanceof GlowProjectile);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = getOwner();
        target.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), damage);
        onImpact(result.getLocation());
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        onImpact(result.getLocation());
    }

    protected void onImpact(Vec3 at) {
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(trailParticle(), at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.12);
            playImpactSound();
            discard();
        }
    }

    protected abstract void playImpactSound();

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.life = tag.getInt("Life");
        this.damage = tag.getFloat("Damage");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", life);
        tag.putFloat("Damage", damage);
    }
}
