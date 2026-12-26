package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.entity.player.AvatarRenderer.class)
public abstract class SelfNametagMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$selfNametag(net.minecraft.world.entity.Entity entity, double distance,
                                   CallbackInfoReturnable<Boolean> cir) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.selfNametag
                && entity == net.minecraft.client.Minecraft.getInstance().player) {
            cir.setReturnValue(true);
        }
    }
}
