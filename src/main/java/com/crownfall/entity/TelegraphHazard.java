package com.crownfall.entity;

import com.crownfall.entity.boss.CrownfallBoss;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A glowing warning circle on the ground. After its warm-up it strikes everything inside it.
 * This is how every telegraphed boss attack and arena hazard in Crownfall works: if you see
 * the circle, step out of it.
 */
public class TelegraphHazard extends Entity {
    public enum Kind {
        /** Lightning strike (Galeborn Wyvern, phase 2). */
        STORM,
        /** Crystal spikes burst out of the ground (Hollow Queen). */
        ERUPTION,
        /** A crystal falls from the sky (Hollow Queen, phase 3). */
        SHARD_RAIN,
        /** Marks where the Wyvern is about to dive. Harmless by itself. */
        DIVE_MARK
    }

    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(TelegraphHazard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(TelegraphHazard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_WARMUP = SynchedEntityData.defineId(TelegraphHazard.class, EntityDataSerializers.INT);

    public static final int LINGER_TICKS = 16;

    private float damage;
    @Nullable private UUID ownerId;
    public int age;

    public TelegraphHazard(EntityType<? extends TelegraphHazard> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static TelegraphHazard spawn(ServerLevel level, @Nullable LivingEntity owner, Vec3 at, Kind kind, float radius, int warmup, float damage) {
        TelegraphHazard hazard = new TelegraphHazard(ModEntities.TELEGRAPH_HAZARD, level);
        double y = CrownfallBoss.groundY(level, at.add(0, 1.5, 0));
        hazard.moveTo(at.x, y + 0.02, at.z, 0, 0);
        hazard.entityData.set(DATA_KIND, kind.ordinal());
        hazard.entityData.set(DATA_RADIUS, radius);
        hazard.entityData.set(DATA_WARMUP, warmup);
        hazard.damage = damage;
        hazard.ownerId = owner == null ? null : owner.getUUID();
        level.addFreshEntity(hazard);
        if (kind != Kind.DIVE_MARK) {
            level.playSound(null, at.x, y, at.z, ModSounds.HAZARD_WARN, SoundSource.HOSTILE, 0.9f, 0.9f + level.random.nextFloat() * 0.2f);
        }
        return hazard;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_KIND, 0);
        builder.define(DATA_RADIUS, 2.0f);
        builder.define(DATA_WARMUP, 30);
    }

    public Kind getKind() {
        int i = this.entityData.get(DATA_KIND);
        return Kind.values()[Math.max(0, Math.min(Kind.values().length - 1, i))];
    }

    public float getRadius() { return this.entityData.get(DATA_RADIUS); }
    public int getWarmup() { return this.entityData.get(DATA_WARMUP); }

    /** 0 while warming up → 1 at the moment of impact. */
    public float getCharge(float partialTick) {
        return Math.min(1.0f, (age + partialTick) / Math.max(1, getWarmup()));
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        int warmup = getWarmup();
        if (level().isClientSide) {
            if (age < warmup && random.nextInt(2) == 0) {
                double a = random.nextDouble() * Math.PI * 2;
                double r = getRadius() * (0.85 + random.nextDouble() * 0.15);
                level().addParticle(ModParticles.WARNING_RUNE, getX() + Math.cos(a) * r, getY() + 0.1, getZ() + Math.sin(a) * r, 0, 0.03, 0);
            }
            return;
        }
        if (age == warmup) {
            impact((ServerLevel) level());
        }
        if (age > warmup + (getKind() == Kind.ERUPTION ? LINGER_TICKS : 2)) {
            discard();
        }
    }

    private void impact(ServerLevel level) {
        Kind kind = getKind();
        if (kind == Kind.DIVE_MARK) return;
        Entity owner = ownerId == null ? null : level.getEntity(ownerId);
        Vec3 c = position();
        float r = getRadius();
        DamageSource source = owner instanceof LivingEntity l ? level.damageSources().indirectMagic(this, l) : level.damageSources().magic();
        for (LivingEntity victim : CrownfallBoss.victimsNear(level, c, r, 3.0)) {
            if (victim.hurt(source, damage)) {
                double up = kind == Kind.ERUPTION ? 0.75 : 0.35;
                victim.push(0, up, 0);
                victim.hurtMarked = true;
            }
        }
        switch (kind) {
            case STORM -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(c.x, c.y, c.z);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                level.playSound(null, c.x, c.y, c.z, ModSounds.HAZARD_STORM, SoundSource.HOSTILE, 2.5f, 0.9f + random.nextFloat() * 0.2f);
                level.sendParticles(ModParticles.STORM_EMBER, c.x, c.y + 0.3, c.z, 30, r * 0.5, 0.2, r * 0.5, 0.15);
            }
            case ERUPTION -> {
                level.playSound(null, c.x, c.y, c.z, ModSounds.HAZARD_ERUPTION, SoundSource.HOSTILE, 1.8f, 0.8f + random.nextFloat() * 0.3f);
                level.sendParticles(ModParticles.CRYSTAL_SPARK, c.x, c.y + 0.5, c.z, 40, r * 0.5, 0.6, r * 0.5, 0.25);
            }
            case SHARD_RAIN -> {
                level.playSound(null, c.x, c.y, c.z, ModSounds.SHARD_IMPACT, SoundSource.HOSTILE, 2.0f, 0.6f);
                level.sendParticles(ModParticles.CRYSTAL_SPARK, c.x, c.y + 0.3, c.z, 35, r * 0.4, 0.3, r * 0.4, 0.3);
                level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3, c.z, 1, 0, 0, 0, 0);
            }
            default -> {
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 16384.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
