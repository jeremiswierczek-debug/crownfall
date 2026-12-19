package com.crownfall.entity;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A spinning shard of violet storm crystal fired by Crystal Wisps and the Hollow Queen. */
public class CrystalShard extends GlowProjectile {
    public CrystalShard(EntityType<? extends CrystalShard> type, Level level) {
        super(type, level);
        this.maxLife = 90;
    }

    @Override
    protected ParticleOptions trailParticle() {
        return ModParticles.CRYSTAL_SPARK;
    }

    @Override
    protected void playImpactSound() {
        level().playSound(null, getX(), getY(), getZ(), ModSounds.SHARD_IMPACT, SoundSource.HOSTILE, 0.8f, 0.9f + random.nextFloat() * 0.3f);
    }
}
