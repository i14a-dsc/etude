package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.GameRenderer.class)
public abstract class VisualMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), require = 0)
    private void etude$classicHurtcam(net.minecraft.client.renderer.state.level.CameraRenderState state,
                                      com.mojang.blaze3d.vertex.PoseStack pose, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.classicHurtcam && state.entityRenderState != null) {
            state.entityRenderState.hurtDir = 0.0f;
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(
            method = "preparePostEffects", at = @At("HEAD"), argsOnly = true, require = 0)
    private java.util.List<net.minecraft.resources.Identifier> etude$postEffects(
            java.util.List<net.minecraft.resources.Identifier> original) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || (!config.saturation && !config.motionBlur)) {
            return original;
        }
        java.util.List<net.minecraft.resources.Identifier> effects = new java.util.ArrayList<>(original);
        if (config.saturation) {
            int amount = Math.round(config.saturationAmount / 25.0f) * 25;
            effects.add(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "etude", "saturation_" + amount));
        }
        if (config.motionBlur) {
            int strength = config.motionBlurStrength <= 20 ? 10
                    : config.motionBlurStrength <= 40 ? 30
                    : config.motionBlurStrength <= 60 ? 50
                    : config.motionBlurStrength <= 80 ? 70 : 90;
            effects.add(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "etude", "motion_blur_" + strength));
        }
        return effects;
    }
}
