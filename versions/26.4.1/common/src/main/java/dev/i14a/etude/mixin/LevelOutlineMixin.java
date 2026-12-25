package dev.i14a.etude.mixin;

import dev.i14a.etude.EtudeConfig;
import dev.i14a.etude.VersionShim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.extract.LevelExtractor.class)
public abstract class LevelOutlineMixin {
    @Inject(method = "extractBlockOutline", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$hideVanillaOutline(net.minecraft.client.Camera camera,
                                          net.minecraft.client.renderer.state.level.LevelRenderState state,
                                          CallbackInfo ci) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled && config.blockOutline) {
            VersionShim.renderBlockOutline();
            ci.cancel();
        }
    }
}
