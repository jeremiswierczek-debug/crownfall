package com.crownfall.entity;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A ball of compressed storm wind fired by the Galeborn Wyvern. Light damage, heavy knockback. */
public class GaleOrb extends GlowProjectile {
    public GaleOrb(EntityType<? extends GaleOrb> type, Level level) {
        super(type, level);
        this.maxLife = 80;
    }

    @Override
    protected ParticleOptions trailParticle() {
        return ModParticles.GALE;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Vec3 push = getDeltaMovement().normalize();
        super.onHitEntity(result);
        if (target instanceof LivingEntity living) {
            living.push(push.x * 1.6, 0.55, push.z * 1.6);
            living.hurtMarked = true;
        }
    }

    @Override
    protected void playImpactSound() {
        level().playSound(null, getX(), getY(), getZ(), ModSounds.GALE_IMPACT, SoundSource.HOSTILE, 1.2f, 0.9f + random.nextFloat() * 0.2f);
    }
}
