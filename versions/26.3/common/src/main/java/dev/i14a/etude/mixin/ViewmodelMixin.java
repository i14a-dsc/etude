package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class)
public abstract class ViewmodelMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), require = 0)
    private void etude$viewmodel(float partialTick, com.mojang.blaze3d.vertex.PoseStack pose,
                                 net.minecraft.client.renderer.SubmitNodeCollector collector,
                                 net.minecraft.client.renderer.state.level.PlayerRenderState player,
                                 net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState state,
                                 CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled) {
            return;
        }
        if (config.viewmodel) {
            pose.translate(config.viewmodelX / 100.0, config.viewmodelY / 100.0, config.viewmodelZ / 100.0);
            float scale = config.viewmodelScale / 100.0f;
            pose.scale(scale, scale, scale);
        }
        if (config.oldAnimations) {
            var minecraft = net.minecraft.client.Minecraft.getInstance();
            if (minecraft.player != null && minecraft.options.keyAttack.isDown()
                    && minecraft.player.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)) {
                pose.translate(0.0, -0.05, 0.0);
                pose.mulPose(new org.joml.Matrix4f().rotationX((float) Math.toRadians(-18.0)));
            }
        }
    }
}
