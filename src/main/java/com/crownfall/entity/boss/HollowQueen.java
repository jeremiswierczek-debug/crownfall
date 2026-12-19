package com.crownfall.entity.boss;

import com.crownfall.entity.CrystalShard;
import com.crownfall.entity.TelegraphHazard;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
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
import net.minecraft.world.phys.Vec3;

/**
 * Final boss — the Hollow Queen, the Shattered Crown.
 *
 * Phase 1: drifts around you firing fans of crystal shards, and blinks to a new spot (a violet
 *          column marks where she will reappear).
 * Phase 2 (below 60%): crystal eruptions — glowing circles under and around you that burst into spikes.
 * Phase 3 (below 30%): shard rain from the sky and a charged nova that sprays shards in every direction.
 */
public class HollowQueen extends CrownfallBoss {
    public static final int S_INTRO = 0, S_DRIFT = 1, S_VOLLEY = 2, S_TELEPORT = 3, S_ERUPTION = 4, S_NOVA = 5, S_RAIN = 6;
    public static final byte EVENT_CAST = 77, EVENT_SCREAM = 78, EVENT_CAST_GROUND = 79;

    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState castAnimation = new AnimationState();
    public final AnimationState castGroundAnimation = new AnimationState();
    public final AnimationState screamAnimation = new AnimationState();
    public final AnimationState novaAnimation = new AnimationState();

    private int stateTicks;
    private int stateDuration = 60;
    private double orbitAngle;
    private int orbitDir = 1;
    private Vec3 teleportTo;

    public HollowQueen(EntityType<? extends HollowQueen> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 400;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 240.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.5);
    }

    // ---- boss info -----------------------------------------------------------------------------------------------
    @Override public int getMaxPhase() { return 3; }
    @Override public int phaseForHealth(float f) { return f <= 0.3f ? 3 : f <= 0.6f ? 2 : 1; }
    @Override public Component getEpithet() { return Component.translatable("entity.crownfall.hollow_queen.epithet"); }
    @Override public int getThemeColor() { return 0xC98BFF; }
    @Override public int getAccentColor() { return 0x3A1D5C; }

    // ---- movement --------------------------------------------------------------------------------------------------
    @Override
    public void travel(Vec3 input) {
        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        }
        this.calculateEntityAnimation(false);
    }

    private void setState(int state, int duration) {
        setAiState(state);
        stateTicks = 0;
        stateDuration = duration;
    }

    private void hoverAt(Vec3 point, double speed) {
        double ground = groundY(level(), point.add(0, 1.5, 0));
        Vec3 p = new Vec3(point.x, Math.max(ground + 1.3, Math.min(point.y, ground + 2.2)), point.z);
        steerTowards(p, speed, 0.08);
    }

    private void hold() {
        setDeltaMovement(getDeltaMovement().scale(0.6));
        hoverAt(position(), 0.1);
    }

    // ---- AI --------------------------------------------------------------------------------------------------------
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying() || !(this.level() instanceof ServerLevel level)) return;
        stateTicks++;
        LivingEntity target = getTarget();
        if (target != null && target.distanceToSqr(this) > 48 * 48) target = null;

        switch (getAiState()) {
            case S_INTRO -> tickIntro(level);
            case S_DRIFT -> tickDrift(target);
            case S_VOLLEY -> tickVolley(level, target);
            case S_TELEPORT -> tickTeleport(level, target);
            case S_ERUPTION -> tickEruption(level, target);
            case S_NOVA -> tickNova(level, target);
            case S_RAIN -> tickRain(level, target);
            default -> setState(S_DRIFT, 40);
        }
        if (this.tickCount % 3 == 0) {
            level.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + 0.3, getZ(), 1, 0.35, 0.2, 0.35, 0.01);
        }
    }

    private void tickIntro(ServerLevel level) {
        if (stateTicks == 1) setShield(80);
        Vec3 home = Vec3.atBottomCenterOf(getHomeOrSelf());
        steerTowards(home.add(0, 1.2 + Math.min(1.3, stateTicks * 0.02), 0), 0.08, 0.1);
        if (stateTicks % 4 == 0) {
            for (int i = 0; i < 6; i++) {
                double a = (stateTicks * 0.2) + i * Math.PI / 3;
                level.sendParticles(ModParticles.CRYSTAL_SPARK, getX() + Math.cos(a) * 2.5, getY() + 0.5 + i * 0.3, getZ() + Math.sin(a) * 2.5,
                        0, -Math.cos(a) * 0.2, 0.02, -Math.sin(a) * 0.2, 1.0);
            }
        }
        if (stateTicks == 32) scream(level);
        if (stateTicks >= 80) setState(S_DRIFT, 30);
    }

    private void scream(ServerLevel level) {
        level.broadcastEntityEvent(this, EVENT_SCREAM);
        level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_SCREAM, SoundSource.HOSTILE, 5.0f, 1.0f);
        level.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + 1.5, getZ(), 60, 1.2, 1.2, 1.2, 0.3);
    }

    private void tickDrift(LivingEntity target) {
        if (target == null) {
            Vec3 home = Vec3.atBottomCenterOf(getHomeOrSelf());
            orbitAngle += 0.01;
            hoverAt(home.add(Math.cos(orbitAngle) * 4, 2, Math.sin(orbitAngle) * 4), 0.12);
            lookAlongDrift();
            return;
        }
        orbitAngle += 0.025 * orbitDir;
        if (random.nextInt(80) == 0) orbitDir = -orbitDir;
        Vec3 point = target.position().add(Math.cos(orbitAngle) * 8, 0, Math.sin(orbitAngle) * 8);
        hoverAt(point, getPhase() >= 3 ? 0.3 : 0.22);
        faceTowards(target.position(), 20f);
        if (stateTicks >= stateDuration) chooseAttack();
    }

    private void lookAlongDrift() {
        Vec3 v = getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-4) faceTowards(position().add(v), 6f);
    }

    private void chooseAttack() {
        int roll = random.nextInt(100);
        int phase = getPhase();
        if (phase == 1) {
            if (roll < 62) setState(S_VOLLEY, 45);
            else setState(S_TELEPORT, 30);
        } else if (phase == 2) {
            if (roll < 35) setState(S_VOLLEY, 45);
            else if (roll < 60) setState(S_TELEPORT, 30);
            else setState(S_ERUPTION, 60);
        } else {
            if (roll < 20) setState(S_VOLLEY, 50);
            else if (roll < 35) setState(S_TELEPORT, 30);
            else if (roll < 60) setState(S_ERUPTION, 70);
            else if (roll < 80) setState(S_NOVA, 55);
            else setState(S_RAIN, 70);
        }
    }

    private void backToDrift() {
        int phase = getPhase();
        setState(S_DRIFT, phase >= 3 ? 25 + random.nextInt(20) : phase == 2 ? 35 + random.nextInt(25) : 45 + random.nextInt(30));
    }

    private Vec3 handPos() {
        float yawRad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad));
        return position().add(forward.scale(0.9)).add(0, 1.9, 0);
    }

    private void tickVolley(ServerLevel level, LivingEntity target) {
        hold();
        if (target == null) {
            backToDrift();
            return;
        }
        faceTowards(target.position(), 25f);
        if (stateTicks == 1) {
            level.broadcastEntityEvent(this, EVENT_CAST);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_CAST, SoundSource.HOSTILE, 3.0f, 1.0f);
        }
        if (stateTicks == 18 || (getPhase() >= 3 && stateTicks == 34)) {
            int count = getPhase() >= 3 ? 7 : 5;
            Vec3 from = handPos();
            Vec3 aim = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize();
            double offset = stateTicks == 34 ? 0.09 : 0.0;
            for (int i = 0; i < count; i++) {
                double spread = (i - (count - 1) / 2.0) * 0.18 + offset;
                fireShard(level, from, aim.yRot((float) spread), 0.7, 5.0f);
            }
            level.playSound(null, getX(), getY(), getZ(), ModSounds.WISP_SHOOT, SoundSource.HOSTILE, 2.0f, 0.7f);
        }
        if (stateTicks >= stateDuration) backToDrift();
    }

    private void fireShard(ServerLevel level, Vec3 from, Vec3 dir, double speed, float damage) {
        CrystalShard shard = new CrystalShard(ModEntities.CRYSTAL_SHARD, level);
        shard.setup(this, from, dir.scale(speed), damage);
        level.addFreshEntity(shard);
    }

    private void tickTeleport(ServerLevel level, LivingEntity target) {
        if (stateTicks == 1) {
            teleportTo = target == null ? null : findTeleportSpot(level, target);
            if (teleportTo == null) {
                backToDrift();
                return;
            }
            setShield(16);
            this.setInvisible(true);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_TELEPORT, SoundSource.HOSTILE, 2.5f, 1.0f);
            level.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + 1.3, getZ(), 50, 0.4, 1.0, 0.4, 0.15);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.3, getZ(), 40, 0.4, 1.0, 0.4, 0.1);
        }
        if (teleportTo == null) return;
        if (stateTicks < 14) {
            setDeltaMovement(Vec3.ZERO);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, teleportTo.x, teleportTo.y + 0.2 + random.nextDouble() * 2.4, teleportTo.z, 4, 0.2, 0.1, 0.2, 0.02);
            level.sendParticles(ModParticles.CRYSTAL_SPARK, teleportTo.x, teleportTo.y + 0.1, teleportTo.z, 2, 0.4, 0.05, 0.4, 0.02);
        }
        if (stateTicks == 14) {
            this.teleportTo(teleportTo.x, teleportTo.y, teleportTo.z);
            this.setInvisible(false);
            level.playSound(null, teleportTo.x, teleportTo.y, teleportTo.z, ModSounds.QUEEN_TELEPORT, SoundSource.HOSTILE, 2.5f, 1.3f);
            level.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + 1.3, getZ(), 50, 0.4, 1.0, 0.4, 0.2);
            if (target != null) faceTowards(target.position(), 360f);
        }
        if (stateTicks >= 20) {
            if (getPhase() >= 2 && random.nextBoolean()) setState(S_VOLLEY, 40);
            else backToDrift();
        }
    }

    private Vec3 findTeleportSpot(ServerLevel level, LivingEntity target) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double a = random.nextDouble() * Math.PI * 2;
            double d = 5.5 + random.nextDouble() * 3.5;
            Vec3 p = target.position().add(Math.cos(a) * d, 0, Math.sin(a) * d);
            double ground = groundY(level, p.add(0, 3, 0));
            if (Math.abs(ground - target.getY()) > 6) continue;
            Vec3 spot = new Vec3(p.x, ground + 1.3, p.z);
            if (level.noCollision(this, getBoundingBox().move(spot.subtract(position())))) {
                return spot;
            }
        }
        return null;
    }

    private void tickEruption(ServerLevel level, LivingEntity target) {
        hold();
        if (target == null) {
            backToDrift();
            return;
        }
        faceTowards(target.position(), 20f);
        if (stateTicks == 1) {
            level.broadcastEntityEvent(this, EVENT_CAST_GROUND);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_CAST, SoundSource.HOSTILE, 3.0f, 0.75f);
        }
        if (stateTicks == 12 || (getPhase() >= 3 && stateTicks == 36)) {
            spawnEruptions(level, target.position());
        }
        if (stateTicks >= stateDuration) backToDrift();
    }

    private void spawnEruptions(ServerLevel level, Vec3 center) {
        TelegraphHazard.spawn(level, this, center, TelegraphHazard.Kind.ERUPTION, 2.2f, 30, 7.0f);
        int ring = getPhase() >= 3 ? 6 : 4;
        double rot = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < ring; i++) {
            double a = rot + i * Math.PI * 2 / ring;
            TelegraphHazard.spawn(level, this, center.add(Math.cos(a) * 4.2, 0, Math.sin(a) * 4.2),
                    TelegraphHazard.Kind.ERUPTION, 1.9f, 36, 7.0f);
        }
    }

    private void tickNova(ServerLevel level, LivingEntity target) {
        hold();
        if (target != null) faceTowards(target.position(), 10f);
        if (stateTicks == 1) {
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_CAST, SoundSource.HOSTILE, 3.0f, 0.55f);
        }
        if (stateTicks < 35) {
            Vec3 c = position().add(0, 1.4, 0);
            for (int i = 0; i < 3; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double b = (random.nextDouble() - 0.5) * Math.PI;
                Vec3 dir = new Vec3(Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b));
                Vec3 from = c.add(dir.scale(3.5));
                level.sendParticles(ModParticles.CRYSTAL_SPARK, from.x, from.y, from.z, 0, -dir.x, -dir.y, -dir.z, 0.18);
            }
        }
        if (stateTicks == 35) {
            Vec3 c = position().add(0, 1.3, 0);
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI * 2 / 16;
                fireShard(level, c, new Vec3(Math.cos(a), 0.05, Math.sin(a)), 0.6, 5.0f);
            }
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_NOVA, SoundSource.HOSTILE, 4.0f, 1.0f);
            level.sendParticles(ModParticles.SHOCKWAVE, getX(), groundY(level, position().add(0, 1, 0)) + 0.05, getZ(), 1, 0, 0, 0, 0);
            level.broadcastEntityEvent(this, EVENT_SCREAM);
        }
        if (stateTicks >= stateDuration) backToDrift();
    }

    private void tickRain(ServerLevel level, LivingEntity target) {
        if (target == null) {
            backToDrift();
            return;
        }
        Vec3 home = position();
        hoverAt(home.add(0, 1, 0), 0.05);
        faceTowards(target.position(), 15f);
        if (stateTicks == 1) {
            level.broadcastEntityEvent(this, EVENT_CAST);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.QUEEN_CAST, SoundSource.HOSTILE, 3.0f, 1.2f);
        }
        if (stateTicks >= 8 && stateTicks <= 56 && stateTicks % 8 == 0) {
            Vec3 at = target.position();
            if (stateTicks > 8) at = at.add((random.nextDouble() - 0.5) * 8, 0, (random.nextDouble() - 0.5) * 8);
            TelegraphHazard.spawn(level, this, at, TelegraphHazard.Kind.SHARD_RAIN, 1.8f, 26, 8.0f);
        }
        if (stateTicks >= stateDuration) backToDrift();
    }

    @Override
    protected void onPhaseChange(int phase) {
        super.onPhaseChange(phase);
        if (this.level() instanceof ServerLevel level) {
            scream(level);
            setInvisible(false);
            setState(S_DRIFT, 45);
        }
    }

    // ---- client animation ------------------------------------------------------------------------------------------
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idleAnimation.startIfStopped(this.tickCount);
            this.novaAnimation.animateWhen(getAiState() == S_NOVA && !isDeadOrDying(), this.tickCount);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EVENT_CAST -> this.castAnimation.start(this.tickCount);
            case EVENT_CAST_GROUND -> this.castGroundAnimation.start(this.tickCount);
            case EVENT_SCREAM, EVENT_PHASE -> this.screamAnimation.start(this.tickCount);
            default -> super.handleEntityEvent(id);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.QUEEN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.QUEEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.QUEEN_DEATH; }
}
