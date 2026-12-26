package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.entity.LivingEntity.class)
public abstract class SwingMixin {
    @Inject(method = "getModifiedSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void etude$swingSpeed(CallbackInfoReturnable<Integer> cir) {
        var config = dev.i14a.etude.EtudeConfig.get();
        if (config.enabled && config.swingSpeed
                && (Object) this == net.minecraft.client.Minecraft.getInstance().player) {
            int percent = Math.max(10, Math.min(200, config.swingSpeedPercent));
            cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValue() * 100.0f / percent)));
        }
    }

    @Inject(method = "getSwingAnimation", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$oldAnimSwing(float partialTick, CallbackInfoReturnable<Float> cir) {
        var config = dev.i14a.etude.EtudeConfig.get();
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (config.enabled && config.oldAnimations && (Object) this == minecraft.player
                && minecraft.options.keyAttack.isDown()
                && minecraft.player.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)) {
            cir.setReturnValue(0.0f);
        }
    }
}
