package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.ItemInHandRenderer.class)
public abstract class ViewmodelMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), require = 0)
    private void etude$viewmodel(float partialTick, com.mojang.blaze3d.vertex.PoseStack pose,
                                 net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers,
                                 net.minecraft.client.player.LocalPlayer player, int light,
                                 CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.viewmodel) {
            pose.translate(config.viewmodelX / 100.0, config.viewmodelY / 100.0, config.viewmodelZ / 100.0);
            float scale = config.viewmodelScale / 100.0f;
            pose.scale(scale, scale, scale);
        }
    }
}
