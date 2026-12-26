package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer.class)
public abstract class HitboxMixin {
    @Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$hitbox(net.minecraft.world.entity.Entity entity, float partialTick,
                              boolean server, CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.customHitbox) {
            return;
        }
        ci.cancel();
        var pos = entity.getPosition(partialTick);
        var delta = pos.subtract(entity.position());
        var box = entity.getBoundingBox().move(delta);
        int boxColor = config.hitboxColor;
        if (config.hitboxTeamColors) {
            int kind = dev.i14a.etude.VersionShim.entityKind(entity);
            boxColor = switch (kind) {
                case 2 -> config.hitboxEnemyColor;
                case 3 -> config.hitboxAllyColor;
                case 4 -> config.hitboxPlayerColor;
                default -> config.hitboxColor;
            };
        }
        var drawBox = config.hitboxHeadBox ? box : new net.minecraft.world.phys.AABB(
                box.minX, box.minY, box.minZ,
                box.maxX, Math.min(box.maxY, box.minY + entity.getEyeHeight()), box.maxZ);
        net.minecraft.gizmos.Gizmos.cuboid(drawBox, net.minecraft.gizmos.GizmoStyle.stroke(
                0xFF000000 | (boxColor & 0xFFFFFF)));
        if (config.hitboxEyeLine) {
            double eyeY = box.minY + entity.getEyeHeight() - 0.01;
            var eyeBox = new net.minecraft.world.phys.AABB(
                    box.minX, eyeY, box.minZ, box.maxX, eyeY + 0.01, box.maxZ);
            net.minecraft.gizmos.Gizmos.cuboid(eyeBox, net.minecraft.gizmos.GizmoStyle.stroke(
                    0xFF000000 | (config.hitboxEyeColor & 0xFFFFFF)));
        }
        if (config.hitboxLook != EtudeConfig.HitboxLook.NONE) {
            var eye = pos.add(0.0, entity.getEyeHeight(), 0.0);
            var look = entity.getViewVector(partialTick);
            var end = eye.add(look.scale(2.0));
            int color = 0xFF000000 | (config.hitboxLookColor & 0xFFFFFF);
            if (config.hitboxLook == EtudeConfig.HitboxLook.ARROW) {
                net.minecraft.gizmos.Gizmos.arrow(eye, end, color);
            } else {
                net.minecraft.gizmos.Gizmos.line(eye, end, color);
            }
        }
    }
}
