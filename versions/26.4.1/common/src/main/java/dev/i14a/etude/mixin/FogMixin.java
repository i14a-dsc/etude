package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.fog.FogRenderer.class)
public abstract class FogMixin {
    @Inject(method = "setupFog", at = @At("RETURN"), require = 0)
    private void etude$fog(net.minecraft.client.Camera camera, int renderDistance,
                           net.minecraft.client.DeltaTracker delta, float partialTick,
                           net.minecraft.client.multiplayer.ClientLevel level, boolean bossFog,
                           CallbackInfoReturnable<net.minecraft.client.renderer.fog.FogData> cir) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.fog) {
            return;
        }
        var fluid = camera.getFogType();
        boolean inFluid = fluid == net.minecraft.world.level.material.FogType.WATER
                || fluid == net.minecraft.world.level.material.FogType.LAVA;
        if (inFluid ? !config.noFluidFog : !config.noFog) {
            return;
        }
        var data = cir.getReturnValue();
        data.environmentalStart = 100000.0f;
        data.environmentalEnd = 100001.0f;
        data.renderDistanceStart = 100000.0f;
        data.renderDistanceEnd = 100001.0f;
        data.skyEnd = 100001.0f;
        data.cloudEnd = 100001.0f;
    }

    @Inject(method = "computeFogColor", at = @At("RETURN"), require = 0)
    private void etude$skyColor(net.minecraft.client.Camera camera, float partialTick,
                                net.minecraft.client.multiplayer.ClientLevel level, int renderDistance,
                                float skyDarken, org.joml.Vector4f out,
                                org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.clientEnvironment && config.customSky) {
            out.x = ((config.skyColor >> 16) & 0xFF) / 255.0f;
            out.y = ((config.skyColor >> 8) & 0xFF) / 255.0f;
            out.z = (config.skyColor & 0xFF) / 255.0f;
        }
    }
}
