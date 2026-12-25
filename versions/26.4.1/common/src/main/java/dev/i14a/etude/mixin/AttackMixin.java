package dev.i14a.etude.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.multiplayer.MultiPlayerGameMode.class)
public abstract class AttackMixin {
    @Inject(method = "attack", at = @At("HEAD"), require = 0)
    private void etude$hit(net.minecraft.world.entity.player.Player player,
                           net.minecraft.world.entity.Entity target, CallbackInfo ci) {
        dev.i14a.etude.VersionShim.hitEffects(target);
        dev.i14a.etude.CombatStats.onHit(player.distanceTo(target));
    }
}
