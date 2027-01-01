package io.github.patiurco.apagavelas.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Partícula luminosa que flota, gira y se desvanece. */
public class FxParticle extends TextureSheetParticle {
    private final float base;

    private FxParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites,
                       float scale, int life, float rise) {
        super(level, x, y, z);
        pickSprite(sprites);
        this.base = scale * (0.8F + random.nextFloat() * 0.5F);
        this.quadSize = base;
        this.lifetime = life + random.nextInt(8);
        this.gravity = -rise;
        this.xd = (random.nextDouble() - 0.5) * 0.04;
        this.yd = random.nextDouble() * 0.03;
        this.zd = (random.nextDouble() - 0.5) * 0.04;
        this.hasPhysics = false;
    }

    static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites, float scale, int life, float rise) {
        return (type, level, x, y, z, dx, dy, dz) -> new FxParticle(level, x, y, z, sprites, scale, life, rise);
    }

    @Override
    public void tick() {
        super.tick();
        float left = 1.0F - (float) age / lifetime;
        this.alpha = Math.min(1.0F, left * 2);
        this.quadSize = base * (0.5F + left * 0.5F);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
