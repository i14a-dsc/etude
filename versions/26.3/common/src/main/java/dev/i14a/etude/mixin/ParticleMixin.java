package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.particle.ParticleEngine.class)
public abstract class ParticleMixin {
    private static final java.util.Map<net.minecraft.core.particles.ParticleType<?>, String> CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$particles(net.minecraft.core.particles.ParticleOptions options,
                                 double x, double y, double z, double vx, double vy, double vz,
                                 CallbackInfoReturnable<net.minecraft.client.particle.Particle> cir) {
        String path = CACHE.computeIfAbsent(options.getType(), type -> {
            var id = net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            return id == null ? "" : id.getPath();
        });
        if (dev.i14a.etude.Particles.shouldBlock(path)) {
            cir.setReturnValue(null);
        }
    }
}
