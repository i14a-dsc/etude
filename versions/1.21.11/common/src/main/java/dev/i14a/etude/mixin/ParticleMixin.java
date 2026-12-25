package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.particle.ParticleEngine.class)
public abstract class ParticleMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$particles(net.minecraft.core.particles.ParticleOptions options,
                                 double x, double y, double z, double vx, double vy, double vz,
                                 CallbackInfoReturnable<net.minecraft.client.particle.Particle> cir) {
        var id = net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
        if (id != null && dev.i14a.etude.Particles.shouldBlock(id.getPath())) {
            cir.setReturnValue(null);
        }
    }
}
