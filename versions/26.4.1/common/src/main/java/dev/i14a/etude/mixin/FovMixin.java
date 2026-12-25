package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.Camera.class)
public abstract class FovMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void etude$fov(float partialTick, CallbackInfoReturnable<Float> cir) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.fovModule) {
            return;
        }
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        float base = minecraft.options.fov().get();
        float fov = cir.getReturnValue();
        boolean sprinting = minecraft.player != null && minecraft.player.isSprinting();
        if (!sprinting || !config.sprintFov) {
            fov = base + (fov - base) * config.speedFovPercent / 100.0f;
        }
        cir.setReturnValue(Math.min(fov, config.maxFov));
    }
}
