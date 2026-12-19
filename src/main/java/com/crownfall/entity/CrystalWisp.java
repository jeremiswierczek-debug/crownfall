package com.crownfall.entity;

import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A drifting light wrapped in crystal fragments. Keeps its distance and fires crystal shards. */
public class CrystalWisp extends Monster implements RangedAttackMob {
    public static final byte EVENT_SHOOT = 73;
    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState shootAnimation = new AnimationState();

    public CrystalWisp(EntityType<? extends CrystalWisp> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 45, 14.0f));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        CrystalShard shard = new CrystalShard(ModEntities.CRYSTAL_SHARD, this.level());
        Vec3 from = this.position().add(0, this.getBbHeight() * 0.5, 0);
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.55, 0).subtract(from).normalize();
        shard.setup(this, from.add(aim.scale(0.6)), aim.scale(0.85), 3.0f);
        this.level().addFreshEntity(shard);
        this.playSound(ModSounds.WISP_SHOOT, 1.0f, 0.9f + this.random.nextFloat() * 0.3f);
        this.level().broadcastEntityEvent(this, EVENT_SHOOT);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SHOOT) {
            this.shootAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idleAnimation.startIfStopped(this.tickCount);
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ModParticles.CRYSTAL_SPARK, getRandomX(0.6), getY() + getBbHeight() * 0.5 + (random.nextDouble() - 0.5) * 0.5,
                        getRandomZ(0.6), 0, -0.01, 0);
            }
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.WISP_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.WISP_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.WISP_DEATH; }
}
