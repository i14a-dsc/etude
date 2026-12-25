package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.ScreenEffectRenderer.class)
public abstract class FireMixin {
    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true, require = 0)
    private static void etude$fire(com.mojang.blaze3d.vertex.PoseStack pose,
                                   net.minecraft.client.renderer.SubmitNodeCollector collector,
                                   net.minecraft.client.renderer.texture.TextureAtlasSprite sprite,
                                   CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.fireOverlay) {
            return;
        }
        if (config.noFire) {
            ci.cancel();
        } else if (config.lowFire) {
            pose.translate(0.0, -config.lowFireOffset / 100.0, 0.0);
        }
    }
}
