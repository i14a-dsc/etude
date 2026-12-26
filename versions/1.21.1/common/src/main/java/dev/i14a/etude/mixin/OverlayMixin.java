package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.Gui.class)
public abstract class OverlayMixin {
    @Inject(method = "renderSpyglassOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$noSpyglass(net.minecraft.client.gui.GuiGraphics graphics,
                                  float scale, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.noOverlay && config.noSpyglass) {
            ci.cancel();
        }
    }
}
