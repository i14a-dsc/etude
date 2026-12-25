package dev.i14a.etude.mixin;

import dev.i14a.etude.VersionShim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void etude$noteClick(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (button == 0 && action == 1) {
            VersionShim.noteLeftClick();
        }
    }
}
