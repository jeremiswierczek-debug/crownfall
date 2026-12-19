package com.crownfall.entity.boss;

import com.crownfall.entity.GaleOrb;
import com.crownfall.entity.TelegraphHazard;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Boss 1 — the Galeborn Wyvern, tyrant of the Storm Spires.
 *
 * Phase 1: circles the spire, telegraphs dives with a marked circle on the ground, then crashes down
 *          and is left stunned on the ground for a few seconds (that's your chance to hit it hard),
 *          and fires bursts of gale orbs that knock you around.
 * Phase 2 (below 50%): faster, triple gale orbs, and calls down storm strikes (glowing circles that
 *          turn into lightning).
 */
public class GalebornWyvern extends CrownfallBoss {
    public static final int S_INTRO = 0, S_CIRCLE = 1, S_DIVE_WINDUP = 2, S_DIVE = 3, S_GROUNDED = 4,
            S_TAKEOFF = 5, S_GUST = 6, S_STORM = 7;
    public static final byte EVENT_ROAR = 74, EVENT_GUST = 75, EVENT_TAIL = 76;

    public final AnimationState flyAnimation = new AnimationState();
    public final AnimationState diveAnimation = new AnimationState();
    public final AnimationState groundedAnimation = new AnimationState();
    public final AnimationState roarAnimation = new AnimationState();
    public final AnimationState gustAnimation = new AnimationState();
    public final AnimationState tailAnimation = new AnimationState();

    private int stateTicks;
    private int stateDuration = 70;
    private Vec3 diveTarget = Vec3.ZERO;
    private double orbitAngle;
    private int farTicks;

    public GalebornWyvern(EntityType<? extends GalebornWyvern> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.xpReward = 300;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 180.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    // ---- boss info -----------------------------------------------------------------------------------------------
    @Override public int getMaxPhase() { return 2; }
    @Override public int phaseForHealth(float f) { return f <= 0.5f ? 2 : 1; }
    @Override public Component getEpithet() { return Component.translatable("entity.crownfall.galeborn_wyvern.epithet"); }
    @Override public int getThemeColor() { return 0x7FE3FF; }
    @Override public int getAccentColor() { return 0x2C4A6E; }
    @Override protected ParticleOptions phaseParticle() { return ModParticles.GALE; }

    // ---- movement ------------------------------------------------------------------------------------------------
    @Override
    public void travel(Vec3 input) {
        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.94));
        }
        this.calculateEntityAnimation(false);
    }

    private void setState(int state, int duration) {
        setAiState(state);
        stateTicks = 0;
        stateDuration = duration;
    }

    private void lookAlongVelocity(float maxTurn) {
        Vec3 v = getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-3) {
            faceTowards(position().add(v), maxTurn);
        }
        float pitch = (float) (-Math.atan2(v.y, Math.sqrt(v.horizontalDistanceSqr()) + 0.05) * (180.0 / Math.PI));
        setXRot(Mth.approach(getXRot(), Mth.clamp(pitch, -35f, 60f), 4f));
    }

    // ---- AI --------------------------------------------------------------------------------------------------------
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying() || !(this.level() instanceof ServerLevel level)) return;
        stateTicks++;
        Vec3 home = Vec3.atCenterOf(getHomeOrSelf());
        LivingEntity target = getTarget();
        if (target != null && horizontalDistSqr(target.position(), home) > 52 * 52) {
            if (++farTicks > 200) {
                setTarget(null);
                farTicks = 0;
            }
            target = null;
        } else {
            farTicks = 0;
        }

        switch (getAiState()) {
            case S_INTRO -> tickIntro(level, home);
            case S_CIRCLE -> tickCircle(home, target);
            case S_DIVE_WINDUP -> tickDiveWindup(level, target);
            case S_DIVE -> tickDive(level);
            case S_GROUNDED -> tickGrounded(level, target);
            case S_TAKEOFF -> tickTakeoff(home);
            case S_GUST -> tickGust(level, home, target);
            case S_STORM -> tickStorm(level, home, target);
            default -> setState(S_CIRCLE, 60);
        }

        int s = getAiState();
        if (s != S_GROUNDED && s != S_DIVE && this.tickCount % 18 == 0) {
            level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_FLAP, SoundSource.HOSTILE, 2.0f, 0.8f + random.nextFloat() * 0.1f);
        }
    }

    private void tickIntro(ServerLevel level, Vec3 home) {
        if (stateTicks == 1) setShield(70);
        orbitAngle += 0.05;
        Vec3 point = home.add(Math.cos(orbitAngle) * 6, 10, Math.sin(orbitAngle) * 6);
        steerTowards(point, 0.45, 0.06);
        lookAlongVelocity(12f);
        if (stateTicks == 22) {
            roar(level);
        }
        if (stateTicks >= 70) setState(S_CIRCLE, 40);
    }

    private void roar(ServerLevel level) {
        level.broadcastEntityEvent(this, EVENT_ROAR);
        level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_ROAR, SoundSource.HOSTILE, 5.0f, 1.0f);
        level.sendParticles(ModParticles.GALE, getX(), getY() + 1, getZ(), 40, 2, 1, 2, 0.2);
    }

    private void tickCircle(Vec3 home, LivingEntity target) {
        orbitAngle += getPhase() >= 2 ? 0.045 : 0.035;
        Vec3 point = home.add(Math.cos(orbitAngle) * 15, 11 + Math.sin(stateTicks * 0.05) * 2, Math.sin(orbitAngle) * 15);
        steerTowards(point, 0.8, 0.08);
        lookAlongVelocity(10f);
        if (stateTicks >= stateDuration && target != null) {
            chooseAttack();
        } else if (stateTicks >= stateDuration * 3) {
            stateTicks = 0;
        }
    }

    private void chooseAttack() {
        int roll = random.nextInt(100);
        boolean enraged = getPhase() >= 2;
        if (enraged && roll < 30) {
            setState(S_STORM, 80);
        } else if (roll < (enraged ? 65 : 55)) {
            setState(S_DIVE_WINDUP, enraged ? 24 : 32);
        } else {
            setState(S_GUST, 56);
        }
    }

    private void tickDiveWindup(ServerLevel level, LivingEntity target) {
        if (target == null) {
            setState(S_CIRCLE, 40);
            return;
        }
        if (stateTicks == 1) {
            diveTarget = new Vec3(target.getX(), groundY(level, target.position().add(0, 1, 0)), target.getZ());
            TelegraphHazard.spawn(level, this, diveTarget, TelegraphHazard.Kind.DIVE_MARK, 3.5f, stateDuration + 8, 0f);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_SCREECH, SoundSource.HOSTILE, 4.0f, 1.0f);
            level.broadcastEntityEvent(this, EVENT_ROAR);
        }
        Vec3 away = new Vec3(getX() - diveTarget.x, 0, getZ() - diveTarget.z);
        if (away.lengthSqr() < 1) away = new Vec3(1, 0, 0);
        Vec3 point = diveTarget.add(away.normalize().scale(13)).add(0, 10, 0);
        steerTowards(point, 0.55, 0.12);
        faceTowards(diveTarget, 15f);
        setXRot(Mth.approach(getXRot(), 20f, 3f));
        if (stateTicks >= stateDuration) setState(S_DIVE, 40);
    }

    private void tickDive(ServerLevel level) {
        Vec3 to = diveTarget.add(0, 0.3, 0).subtract(position());
        double speed = getPhase() >= 2 ? 1.5 : 1.25;
        setDeltaMovement(to.normalize().scale(Math.min(speed, to.length())));
        faceTowards(diveTarget, 30f);
        setXRot(Mth.approach(getXRot(), 50f, 8f));
        if (stateTicks % 2 == 0) {
            level.sendParticles(ModParticles.GALE, getX(), getY() + 1, getZ(), 3, 0.8, 0.5, 0.8, 0.02);
        }
        if (to.length() < 1.6 || stateTicks >= stateDuration) {
            diveImpact(level);
            setState(S_GROUNDED, getPhase() >= 2 ? 42 : 58);
        }
    }

    private void diveImpact(ServerLevel level) {
        double gy = groundY(level, position().add(0, 2, 0));
        setPos(getX(), gy, getZ());
        setDeltaMovement(Vec3.ZERO);
        setXRot(0);
        Vec3 c = position();
        for (LivingEntity victim : victimsNear(level, c, 4.0, 3.0)) {
            if (victim.hurt(this.damageSources().mobAttack(this), 8.0f)) {
                Vec3 away = victim.position().subtract(c).multiply(1, 0, 1);
                if (away.lengthSqr() < 1.0E-4) away = new Vec3(1, 0, 0);
                away = away.normalize();
                victim.push(away.x * 1.4, 0.6, away.z * 1.4);
                victim.hurtMarked = true;
            }
        }
        level.playSound(null, c.x, c.y, c.z, ModSounds.WYVERN_IMPACT, SoundSource.HOSTILE, 4.0f, 0.8f);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ModParticles.SHOCKWAVE, c.x, c.y + 0.05, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ModParticles.GALE, c.x, c.y + 0.5, c.z, 40, 2.5, 0.4, 2.5, 0.25);
        BlockState ground = level.getBlockState(BlockPos.containing(c.x, c.y - 0.5, c.z));
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), c.x, c.y + 0.2, c.z, 80, 2.5, 0.2, 2.5, 0.3);
        }
    }

    private void tickGrounded(ServerLevel level, LivingEntity target) {
        setDeltaMovement(getDeltaMovement().multiply(0.5, 0, 0.5));
        if (target != null) {
            faceTowards(target.position(), 4f);
            if (stateTicks == 22 && target.distanceToSqr(this) < 6 * 6) {
                level.broadcastEntityEvent(this, EVENT_TAIL);
                level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_GUST, SoundSource.HOSTILE, 2.0f, 0.7f);
            }
            if (stateTicks == 30) {
                for (LivingEntity victim : victimsNear(level, position(), 5.0, 3.0)) {
                    if (victim.hurt(this.damageSources().mobAttack(this), 5.0f)) {
                        Vec3 away = victim.position().subtract(position()).multiply(1, 0, 1).normalize();
                        victim.push(away.x * 1.2, 0.4, away.z * 1.2);
                        victim.hurtMarked = true;
                    }
                }
            }
        }
        if (stateTicks % 10 == 0) {
            level.sendParticles(ModParticles.STORM_EMBER, getX(), getY() + 1.5, getZ(), 4, 1, 0.5, 1, 0.02);
        }
        if (stateTicks >= stateDuration) {
            setState(S_TAKEOFF, 26);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_FLAP, SoundSource.HOSTILE, 3.0f, 0.7f);
        }
    }

    private void tickTakeoff(Vec3 home) {
        Vec3 point = new Vec3(getX() + (home.x - getX()) * 0.3, home.y + 11, getZ() + (home.z - getZ()) * 0.3);
        steerTowards(point, 0.6, 0.1);
        lookAlongVelocity(8f);
        if (stateTicks >= stateDuration) {
            setState(S_CIRCLE, getPhase() >= 2 ? 35 + random.nextInt(25) : 50 + random.nextInt(40));
        }
    }

    private void tickGust(ServerLevel level, Vec3 home, LivingEntity target) {
        if (target == null) {
            setState(S_CIRCLE, 40);
            return;
        }
        Vec3 away = new Vec3(getX() - target.getX(), 0, getZ() - target.getZ());
        if (away.lengthSqr() < 1) away = new Vec3(1, 0, 0);
        Vec3 point = target.position().add(away.normalize().scale(12)).add(0, 7, 0);
        if (horizontalDistSqr(point, home) > 30 * 30) {
            point = home.add(point.subtract(home).multiply(1, 0, 1).normalize().scale(30)).add(0, 9, 0);
        }
        steerTowards(point, 0.5, 0.1);
        faceTowards(target.position(), 20f);
        setXRot(Mth.approach(getXRot(), 10f, 3f));
        if (stateTicks == 15 || stateTicks == 28 || stateTicks == 41) {
            fireGust(level, target);
        }
        if (stateTicks >= stateDuration) setState(S_CIRCLE, getPhase() >= 2 ? 30 + random.nextInt(25) : 45 + random.nextInt(35));
    }

    private void fireGust(ServerLevel level, LivingEntity target) {
        level.broadcastEntityEvent(this, EVENT_GUST);
        level.playSound(null, getX(), getY(), getZ(), ModSounds.WYVERN_GUST, SoundSource.HOSTILE, 3.0f, 1.0f);
        float yawRad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad));
        Vec3 mouth = position().add(forward.scale(2.4)).add(0, 1.3, 0);
        Vec3 aim = target.position().add(target.getDeltaMovement().scale(8)).add(0, target.getBbHeight() * 0.5, 0).subtract(mouth).normalize();
        int shots = getPhase() >= 2 ? 3 : 1;
        for (int i = 0; i < shots; i++) {
            double spread = (i - (shots - 1) / 2.0) * 0.22;
            Vec3 dir = aim.yRot((float) spread);
            GaleOrb orb = new GaleOrb(ModEntities.GALE_ORB, level);
            orb.setup(this, mouth, dir.scale(0.85), 4.0f);
            level.addFreshEntity(orb);
        }
    }

    private void tickStorm(ServerLevel level, Vec3 home, LivingEntity target) {
        orbitAngle += 0.02;
        Vec3 point = home.add(Math.cos(orbitAngle) * 5, 16, Math.sin(orbitAngle) * 5);
        steerTowards(point, 0.6, 0.08);
        if (target != null) faceTowards(target.position(), 10f);
        if (stateTicks == 6) roar(level);
        if (target != null && stateTicks >= 15 && stateTicks <= 63 && (stateTicks - 15) % 12 == 0) {
            Vec3 at = target.position();
            if (stateTicks > 15) {
                at = at.add((random.nextDouble() - 0.5) * 10, 0, (random.nextDouble() - 0.5) * 10);
            }
            TelegraphHazard.spawn(level, this, at, TelegraphHazard.Kind.STORM, 2.6f, 28, 6.0f);
        }
        if (stateTicks >= stateDuration) setState(S_CIRCLE, 35 + random.nextInt(25));
    }

    // ---- damage ------------------------------------------------------------------------------------------------------
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getAiState() == S_GROUNDED) {
            amount *= 1.3f;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!this.level().isClientSide) {
            double gy = groundY(this.level(), position().add(0, 1, 0));
            if (getY() > gy + 0.05) {
                setPos(getX(), Math.max(gy, getY() - 0.2), getZ());
            }
        }
    }

    // ---- client animation ------------------------------------------------------------------------------------------
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            int s = getAiState();
            boolean alive = !this.isDeadOrDying();
            this.flyAnimation.animateWhen(alive && s != S_GROUNDED && s != S_DIVE, this.tickCount);
            this.diveAnimation.animateWhen(alive && s == S_DIVE, this.tickCount);
            this.groundedAnimation.animateWhen(alive && s == S_GROUNDED, this.tickCount);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EVENT_ROAR -> this.roarAnimation.start(this.tickCount);
            case EVENT_GUST -> this.gustAnimation.start(this.tickCount);
            case EVENT_TAIL -> this.tailAnimation.start(this.tickCount);
            case EVENT_PHASE -> this.roarAnimation.start(this.tickCount);
            default -> super.handleEntityEvent(id);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.WYVERN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.WYVERN_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.WYVERN_DEATH; }
}
