package dev.i14a.etude;

public final class HitParticle extends net.minecraft.client.particle.SingleQuadParticle {
    protected HitParticle(net.minecraft.client.multiplayer.ClientLevel level,
                          double x, double y, double z, double vx, double vy, double vz,
                          net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) {
        super(level, x, y, z, vx, vy, vz, sprite);
        this.lifetime = 12;
        this.quadSize = 0.18f;
        int color = EtudeConfig.get().hitColor;
        setColor(((color >> 16) & 0xFF) / 255.0f, ((color >> 8) & 0xFF) / 255.0f, (color & 0xFF) / 255.0f);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static final class Type extends net.minecraft.core.particles.SimpleParticleType {
        public Type() {
            super(false);
        }
    }

    public static final class Provider implements net.minecraft.client.particle.ParticleProvider<
            net.minecraft.core.particles.SimpleParticleType> {
        private final net.minecraft.client.particle.SpriteSet sprites;

        public Provider(net.minecraft.client.particle.SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public net.minecraft.client.particle.Particle createParticle(
                net.minecraft.core.particles.SimpleParticleType type,
                net.minecraft.client.multiplayer.ClientLevel level,
                double x, double y, double z, double vx, double vy, double vz,
                net.minecraft.util.RandomSource random) {
            return new HitParticle(level, x, y, z, vx, vy, vz, sprites.get(random));
        }
    }
}
