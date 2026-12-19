package com.crownfall.entity;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A little crystal critter. Weak alone, annoying in swarms. Shatters into sparkles when it dies. */
public class Shardling extends Monster {
    public static final byte EVENT_BITE = 72;
    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState biteAnimation = new AnimationState();

    public Shardling(EntityType<? extends Shardling> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 2.5)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.35f));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.level().broadcastEntityEvent(this, EVENT_BITE);
        return super.doHurtTarget(target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_BITE) {
            this.biteAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idleAnimation.startIfStopped(this.tickCount);
            if (this.random.nextInt(12) == 0) {
                this.level().addParticle(ModParticles.CRYSTAL_SPARK, getRandomX(0.5), getY() + 0.5, getRandomZ(0.5), 0, 0.02, 0);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.CRYSTAL_SPARK, getX(), getY() + 0.3, getZ(), 20, 0.3, 0.2, 0.3, 0.15);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.SHARDLING_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.SHARDLING_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.SHARDLING_DEATH; }
    @Override public float getVoicePitch() { return 1.2f + (this.random.nextFloat() - 0.5f) * 0.3f; }
}
