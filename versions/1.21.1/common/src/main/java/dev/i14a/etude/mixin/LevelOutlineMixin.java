package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
public abstract class LevelOutlineMixin {
    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$outline(com.mojang.blaze3d.vertex.PoseStack pose,
                               com.mojang.blaze3d.vertex.VertexConsumer consumer,
                               net.minecraft.world.entity.Entity entity,
                               double camX, double camY, double camZ,
                               net.minecraft.core.BlockPos pos,
                               net.minecraft.world.level.block.state.BlockState state,
                               CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.blockOutline) {
            return;
        }
        ci.cancel();
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        int stroke;
        int fill;
        if (config.outlineMode == EtudeConfig.OutlineMode.BEDROCK) {
            stroke = 0;
            fill = 0x59FFFFFF;
        } else {
            int outline = config.outlineRgb ? rgb() : config.outlineColor;
            int overlay = config.outlineRgb ? rgb() : config.overlayColor;
            stroke = (config.outlineOpacity * 255 / 100 << 24) | (outline & 0xFFFFFF);
            fill = (config.overlayOpacity * 255 / 100 << 24) | (overlay & 0xFFFFFF);
        }
        var shape = state.getShape(minecraft.level, pos);
        var boxes = shape.isEmpty()
                ? java.util.List.of(new net.minecraft.world.phys.AABB(pos))
                : shape.toAabbs().stream().map(box -> box.move(pos)).toList();
        if ((fill >>> 24) > 0) {
            var fillConsumer = minecraft.renderBuffers().bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.debugFilledBox());
            for (var box : boxes) {
                var b = box.inflate(0.002);
                net.minecraft.client.renderer.LevelRenderer.addChainedFilledBoxVertices(pose, fillConsumer,
                        b.minX - camX, b.minY - camY, b.minZ - camZ,
                        b.maxX - camX, b.maxY - camY, b.maxZ - camZ,
                        ((fill >> 16) & 0xFF) / 255.0f, ((fill >> 8) & 0xFF) / 255.0f,
                        (fill & 0xFF) / 255.0f, ((fill >>> 24) & 0xFF) / 255.0f);
            }
        }
        if ((stroke >>> 24) > 0) {
            var lineConsumer = minecraft.renderBuffers().bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.lines());
            for (var box : boxes) {
                var b = box.inflate(0.002);
                net.minecraft.client.renderer.LevelRenderer.renderLineBox(pose, lineConsumer,
                        b.minX - camX, b.minY - camY, b.minZ - camZ,
                        b.maxX - camX, b.maxY - camY, b.maxZ - camZ,
                        ((stroke >> 16) & 0xFF) / 255.0f, ((stroke >> 8) & 0xFF) / 255.0f,
                        (stroke & 0xFF) / 255.0f, ((stroke >>> 24) & 0xFF) / 255.0f);
            }
        }
    }

    private static int rgb() {
        float hue = (System.currentTimeMillis() % 4000) / 4000.0f;
        return java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
    }
}
