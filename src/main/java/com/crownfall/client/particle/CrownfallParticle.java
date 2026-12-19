package com.crownfall.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** One particle class with a few styles: crystal sparks, gale wisps, warning runes and storm embers. */
public class CrownfallParticle extends TextureSheetParticle {
    public enum Style { SPARK, GALE, RUNE, EMBER }

    private final SpriteSet sprites;
    private final Style style;
    private final float baseSize;
    private final float baseAlpha;

    protected CrownfallParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                                SpriteSet sprites, Style style) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.style = style;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        switch (style) {
            case SPARK -> {
                this.lifetime = 12 + random.nextInt(14);
                this.quadSize = 0.07f + random.nextFloat() * 0.08f;
                this.friction = 0.88f;
                float w = random.nextFloat() * 0.4f;
                this.setColor(0.78f + w * 0.5f, 0.55f + w, 1.0f);
                this.pickSprite(sprites);
                this.alpha = 1.0f;
            }
            case GALE -> {
                this.lifetime = 18 + random.nextInt(12);
                this.quadSize = 0.22f + random.nextFloat() * 0.2f;
                this.friction = 0.9f;
                float w = random.nextFloat() * 0.15f;
                this.setColor(0.85f + w, 0.95f, 1.0f);
                this.alpha = 0.7f;
                this.setSpriteFromAge(sprites);
            }
            case RUNE -> {
                this.lifetime = 16 + random.nextInt(8);
                this.quadSize = 0.16f + random.nextFloat() * 0.06f;
                this.friction = 0.95f;
                this.setColor(1.0f, 0.5f, 0.32f);
                this.alpha = 0.95f;
                this.pickSprite(sprites);
            }
            case EMBER -> {
                this.lifetime = 30 + random.nextInt(25);
                this.quadSize = 0.05f + random.nextFloat() * 0.04f;
                this.friction = 0.96f;
                this.setColor(0.6f, 0.92f, 1.0f);
                this.alpha = 1.0f;
                this.pickSprite(sprites);
            }
        }
        this.baseSize = this.quadSize;
        this.baseAlpha = this.alpha;
    }

    @Override
    public void tick() {
        super.tick();
        float life = (float) this.age / (float) this.lifetime;
        switch (style) {
            case SPARK -> {
                this.quadSize = baseSize * (1.0f - life * 0.7f);
                this.alpha = life > 0.6f ? baseAlpha * (1.0f - (life - 0.6f) / 0.4f) : baseAlpha;
                if (random.nextInt(4) == 0) this.pickSprite(sprites);
            }
            case GALE -> {
                this.setSpriteFromAge(sprites);
                this.quadSize = baseSize * (1.0f + life * 1.2f);
                this.alpha = baseAlpha * (1.0f - life);
            }
            case RUNE -> {
                this.alpha = baseAlpha * (1.0f - life);
                this.quadSize = baseSize * (1.0f + life * 0.3f);
            }
            case EMBER -> {
                this.alpha = (0.6f + 0.4f * Mth.sin(this.age * 0.8f)) * (1.0f - life);
                this.xd += (random.nextFloat() - 0.5f) * 0.004f;
                this.zd += (random.nextFloat() - 0.5f) * 0.004f;
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final Style style;

        public Provider(SpriteSet sprites, Style style) {
            this.sprites = sprites;
            this.style = style;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new CrownfallParticle(level, x, y, z, dx, dy, dz, sprites, style);
        }
    }
}
