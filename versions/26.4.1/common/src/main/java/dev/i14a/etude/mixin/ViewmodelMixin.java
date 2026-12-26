package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class)
public abstract class ViewmodelMixin {
    private static float oldAnimProgress;
    private static long oldAnimLast;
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
            boolean active = minecraft.player != null && minecraft.options.keyAttack.isDown()
                    && minecraft.player.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS);
            long now = System.nanoTime();
            float dt = oldAnimLast == 0 ? 0.016f : Math.min(0.1f, (now - oldAnimLast) / 1.0e9f);
            oldAnimLast = now;
            float target = active ? 1.0f : 0.0f;
            float step = dt * 12.0f;
            oldAnimProgress += Math.max(-step, Math.min(step, target - oldAnimProgress));
            if (active) {
                state.mainHandHeight = 1.0f;
                state.oldMainHandHeight = 1.0f;
            }
            if (oldAnimProgress > 0.001f) {
                pose.translate(0.0, -0.05 * oldAnimProgress, 0.0);
                pose.mulPose(new org.joml.Matrix4f()
                        .rotationX((float) Math.toRadians(-18.0 * oldAnimProgress)));
            }
        } else {
            oldAnimProgress = 0.0f;
        }
    }
}
