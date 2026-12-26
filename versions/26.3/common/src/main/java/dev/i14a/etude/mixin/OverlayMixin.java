package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.Hud.class)
public abstract class OverlayMixin {
    @Inject(method = "extractTextureOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$noPumpkin(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                 net.minecraft.resources.Identifier texture, float alpha,
                                 CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.noOverlay && config.noPumpkin
                && texture.getPath().contains("pumpkin")) {
            ci.cancel();
        }
    }

    @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                  net.minecraft.world.entity.Entity entity, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.noOverlay && config.noVignette) {
            ci.cancel();
        }
    }

    @Inject(method = "extractPortalOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$noPortal(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                float alpha, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.noOverlay && config.noPortal) {
            ci.cancel();
        }
    }

    @Inject(method = "extractSpyglassOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$noSpyglass(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                  float scale, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.noOverlay && config.noSpyglass) {
            ci.cancel();
        }
    }
}
