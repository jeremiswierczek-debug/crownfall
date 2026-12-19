package com.crownfall.entity.boss;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Shared logic for Crownfall bosses: phases, a home position, intro/transition invulnerability,
 * leaving when nobody is around, and a long dramatic death.
 */
public abstract class CrownfallBoss extends Monster implements net.minecraft.world.entity.PowerableMob {
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(CrownfallBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(CrownfallBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SHIELDED = SynchedEntityData.defineId(CrownfallBoss.class, EntityDataSerializers.BOOLEAN);

    public static final int DEATH_TICKS = 70;
    public static final byte EVENT_PHASE = 70;

    @Nullable protected BlockPos home;
    protected int shieldTicks;
    protected int lonelyTicks;

    protected CrownfallBoss(EntityType<? extends CrownfallBoss> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, 1);
        builder.define(DATA_STATE, 0);
        builder.define(DATA_SHIELDED, false);
    }

    // ---- info used by the boss HUD -------------------------------------------------------------------------------
    public int getPhase() { return this.entityData.get(DATA_PHASE); }
    protected void setPhaseData(int phase) { this.entityData.set(DATA_PHASE, phase); }
    public int getAiState() { return this.entityData.get(DATA_STATE); }
    protected void setAiState(int state) { this.entityData.set(DATA_STATE, state); }
    public boolean isShielded() { return this.entityData.get(DATA_SHIELDED); }

    /** Drives the shimmering shield layer on the client. */
    @Override
    public boolean isPowered() { return isShielded(); }

    public abstract int getMaxPhase();
    public abstract int phaseForHealth(float fraction);
    /** Short epithet shown under the boss name. */
    public abstract Component getEpithet();
    /** Main colour used by the HUD (0xRRGGBB). */
    public abstract int getThemeColor();
    /** Secondary colour used by the HUD. */
    public abstract int getAccentColor();

    public void setHome(BlockPos pos) { this.home = pos.immutable(); }

    public BlockPos getHomeOrSelf() {
        if (home == null) home = this.blockPosition();
        return home;
    }

    protected void setShield(int ticks) {
        this.shieldTicks = ticks;
        this.entityData.set(DATA_SHIELDED, ticks > 0);
    }

    // ---- ticking ---------------------------------------------------------------------------------------------------
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (shieldTicks > 0 && --shieldTicks == 0) {
            this.entityData.set(DATA_SHIELDED, false);
        }
        int wanted = phaseForHealth(this.getHealth() / this.getMaxHealth());
        if (wanted > getPhase()) {
            setPhaseData(wanted);
            onPhaseChange(wanted);
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            if (++lonelyTicks > 900) {
                leave();
            }
        } else {
            lonelyTicks = 0;
        }
    }

    protected void onPhaseChange(int phase) {
        setShield(40);
        this.level().broadcastEntityEvent(this, EVENT_PHASE);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, getX(), getY(), getZ(), ModSounds.BOSS_PHASE, SoundSource.HOSTILE, 4.0f, 1.0f);
            serverLevel.sendParticles(phaseParticle(), getX(), getY() + getBbHeight() * 0.5, getZ(), 120, 1.5, 1.5, 1.5, 0.35);
            for (Player p : serverLevel.getEntitiesOfClass(Player.class, getBoundingBox().inflate(6.0))) {
                Vec3 away = p.position().subtract(position()).multiply(1, 0, 1);
                if (away.lengthSqr() < 1.0E-4) away = new Vec3(1, 0, 0);
                away = away.normalize();
                p.push(away.x * 1.3, 0.45, away.z * 1.3);
                p.hurtMarked = true;
            }
        }
    }

    protected net.minecraft.core.particles.ParticleOptions phaseParticle() {
        return ModParticles.CRYSTAL_SPARK;
    }

    /** Leaves the fight when no player is around, so the boss can be summoned again later. */
    protected void leave() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(phaseParticle(), getX(), getY() + 1, getZ(), 60, 1, 1, 1, 0.2);
        }
        this.discard();
    }

    // ---- damage ----------------------------------------------------------------------------------------------------
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (shieldTicks > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (this.level() instanceof ServerLevel serverLevel && source.getEntity() instanceof Player) {
                serverLevel.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + getBbHeight() * 0.6, getZ(), 6, 0.5, 0.5, 0.5, 0.1);
            }
            return false;
        }
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING)) return false;
        return super.hurt(source, amount);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        this.yBodyRot = this.getYRot();
        return animStep;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    // ---- death -------------------------------------------------------------------------------------------------------
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.deathTime % 5 == 0) {
                serverLevel.sendParticles(phaseParticle(), getX(), getY() + getBbHeight() * 0.5, getZ(), 25,
                        getBbWidth() * 0.5, getBbHeight() * 0.5, getBbWidth() * 0.5, 0.25);
            }
            if (this.deathTime % 14 == 0) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                        getX() + (random.nextDouble() - 0.5) * getBbWidth(), getY() + random.nextDouble() * getBbHeight(),
                        getZ() + (random.nextDouble() - 0.5) * getBbWidth(), 1, 0, 0, 0, 0);
            }
            if (this.deathTime >= DEATH_TICKS && !this.isRemoved()) {
                serverLevel.sendParticles(phaseParticle(), getX(), getY() + getBbHeight() * 0.5, getZ(), 200, 2, 2, 2, 0.5);
                serverLevel.playSound(null, getX(), getY(), getZ(), ModSounds.BOSS_VICTORY, SoundSource.HOSTILE, 3.0f, 1.0f);
                this.level().broadcastEntityEvent(this, (byte) 60);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    // ---- helpers for attacks -----------------------------------------------------------------------------------
    /** Players and other non-hostile creatures near a point (never the boss or its monster friends). */
    public static List<LivingEntity> victimsNear(Level level, Vec3 center, double radius, double height) {
        return level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center.x - radius, center.y - 1.0, center.z - radius, center.x + radius, center.y + height, center.z + radius),
                e -> e.isAlive() && !(e instanceof Enemy) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                        && horizontalDistSqr(e.position(), center) <= radius * radius);
    }

    public static double horizontalDistSqr(Vec3 a, Vec3 b) {
        double dx = a.x - b.x, dz = a.z - b.z;
        return dx * dx + dz * dz;
    }

    /** Finds the top of the ground under a point (up to 24 blocks down). Returns the point's own Y if nothing is found. */
    public static double groundY(Level level, Vec3 pos) {
        BlockPos.MutableBlockPos m = BlockPos.containing(pos).mutable();
        for (int i = 0; i < 24; i++) {
            if (!level.getBlockState(m).getCollisionShape(level, m).isEmpty()) {
                return m.getY() + level.getBlockState(m).getCollisionShape(level, m).max(net.minecraft.core.Direction.Axis.Y);
            }
            m.move(0, -1, 0);
        }
        return pos.y;
    }

    protected void faceTowards(Vec3 point, float maxTurn) {
        double dx = point.x - getX();
        double dz = point.z - getZ();
        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float newYaw = net.minecraft.util.Mth.approachDegrees(getYRot(), yaw, maxTurn);
        this.setYRot(newYaw);
        this.yBodyRot = newYaw;
        this.yHeadRot = newYaw;
    }

    /** Smoothly steers the velocity toward a point (used by hovering/flying bosses). */
    protected void steerTowards(Vec3 point, double maxSpeed, double acceleration) {
        Vec3 to = point.subtract(position());
        double dist = to.length();
        Vec3 desired = dist > 1.0E-3 ? to.scale(Math.min(maxSpeed, dist * 0.2) / dist) : Vec3.ZERO;
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.add(desired.subtract(v).scale(acceleration)));
    }

    // ---- saving ------------------------------------------------------------------------------------------------------
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            tag.putInt("HomeX", home.getX());
            tag.putInt("HomeY", home.getY());
            tag.putInt("HomeZ", home.getZ());
        }
        tag.putInt("Phase", getPhase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            home = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        if (tag.contains("Phase")) setPhaseData(Math.max(1, tag.getInt("Phase")));
    }
}
