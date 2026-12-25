package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import dev.i14a.etude.EtudeHud;
import dev.i14a.etude.VersionShim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void etude$centeredCrosshair(net.minecraft.client.gui.GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.crosshair) {
            EtudeHud.drawCrosshair(VersionShim.canvas(graphics));
            ci.cancel();
        }
    }
    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void etude$hideVanillaEffects(net.minecraft.client.gui.GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.effects.enabled) {
            ci.cancel();
        }
    }
}
