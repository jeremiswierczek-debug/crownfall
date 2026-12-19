package com.crownfall.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A flat ring that races outward along the ground (warhammer slam, wyvern crash, queen nova). */
public class ShockwaveParticle extends TextureSheetParticle {
    protected ShockwaveParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.lifetime = 14;
        this.quadSize = 0.5f;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        this.xd = this.yd = this.zd = 0.0;
        this.setColor(0.85f, 0.8f, 1.0f);
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void render(VertexConsumer vc, Camera camera, float partialTick) {
        Vec3 cam = camera.getPosition();
        float x = (float) (Mth.lerp(partialTick, this.xo, this.x) - cam.x());
        float y = (float) (Mth.lerp(partialTick, this.yo, this.y) - cam.y());
        float z = (float) (Mth.lerp(partialTick, this.zo, this.z) - cam.z());
        float life = Mth.clamp((this.age + partialTick) / this.lifetime, 0.0f, 1.0f);
        float r = 0.5f + (1.0f - (1.0f - life) * (1.0f - life)) * 5.5f;
        float a = 0.9f * (1.0f - life);
        float u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
        int light = 0xF000F0;
        vc.addVertex(x - r, y, z - r).setUv(u0, v0).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x - r, y, z + r).setUv(u0, v1).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x + r, y, z + r).setUv(u1, v1).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x + r, y, z - r).setUv(u1, v0).setColor(rCol, gCol, bCol, a).setLight(light);
        // underside, so it is visible from below too
        vc.addVertex(x + r, y, z - r).setUv(u1, v0).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x + r, y, z + r).setUv(u1, v1).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x - r, y, z + r).setUv(u0, v1).setColor(rCol, gCol, bCol, a).setLight(light);
        vc.addVertex(x - r, y, z - r).setUv(u0, v0).setColor(rCol, gCol, bCol, a).setLight(light);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new ShockwaveParticle(level, x, y, z, sprites);
        }
    }
}
