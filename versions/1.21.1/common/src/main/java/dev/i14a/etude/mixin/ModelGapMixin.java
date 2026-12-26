package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.texture.TextureAtlasSprite.class)
public abstract class ModelGapMixin {
    @Inject(method = "uvShrinkRatio", at = @At("HEAD"), cancellable = true, require = 0)
    private void etude$modelGapFix(CallbackInfoReturnable<Float> cir) {
        var config = dev.i14a.etude.EtudeConfig.get();
        if (config.enabled && config.modelGapFix) {
            cir.setReturnValue(0.0f);
        }
    }
}
