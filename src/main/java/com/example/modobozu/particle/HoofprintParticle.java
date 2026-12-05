package com.example.modobozu.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class HoofprintParticle extends TextureSheetParticle {

    private final float yaw;

    protected HoofprintParticle(ClientLevel level, double x, double y, double z,
                                float yaw, int textureIndex, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.lifetime = 300;
        this.gravity = 0f;
        this.friction = 1f;
        this.hasPhysics = false;
        this.quadSize = 0.6f;
        this.yaw = yaw;

        // Pick the exact texture from the JSON based on the index (20 is the max amount of textures)
        this.setSprite(sprites.get(textureIndex, 20));

        this.setColor(0.55f, 0.4f, 0.25f);
        this.setAlpha(0.85f);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 camPos = camera.getPosition();
        float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camPos.x());
        float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camPos.y());
        float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camPos.z());

        float size = this.getQuadSize(partialTicks);
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = this.getLightColor(partialTicks);

        float yawRad = (float) Math.toRadians(this.yaw + 180);
        float cos = Mth.cos(yawRad);
        float sin = Mth.sin(yawRad);

        float[][] local = {{-size, -size}, {-size, size}, {size, size}, {size, -size}};
        float[][] uvs = {{u1, v1}, {u1, v0}, {u0, v0}, {u0, v1}};

        float r = this.rCol, g = this.gCol, b = this.bCol, a = this.alpha;

        for (int i = 0; i < 4; i++) {
            float lx = local[i][0];
            float lz = local[i][1];
            float rx = lx * cos - lz * sin;
            float rz = lx * sin + lz * cos;
            buffer.addVertex(x + rx, y, z + rz).setUv(uvs[i][0], uvs[i][1]).setColor(r, g, b, a).setLight(light);
        }
    }

    public static class Provider implements ParticleProvider<HoofprintParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(HoofprintParticleOptions type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new HoofprintParticle(level, x, y, z, type.yaw(), type.textureIndex(), this.sprites);
        }
    }
}