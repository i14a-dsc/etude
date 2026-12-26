package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.Minecraft.class)
public abstract class NoPauseMixin {
    @Inject(method = "pauseGame", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$noPause(boolean suppressPause, CallbackInfo ci) {
        var config = dev.i14a.etude.EtudeConfig.get();
        if (!config.enabled || dev.i14a.etude.EscHold.bypass) {
            return;
        }
        boolean active = net.minecraft.client.Minecraft.getInstance().isWindowActive();
        if (!active && config.noPause) {
            ci.cancel();
        } else if (active && config.noEscPause) {
            ci.cancel();
        }
    }
}
