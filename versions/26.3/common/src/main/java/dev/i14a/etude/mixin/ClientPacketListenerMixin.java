package dev.i14a.etude.mixin;

import dev.i14a.etude.ServerStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleSetTime", at = @At("HEAD"), cancellable = true)
    private void etude$serverStats(net.minecraft.network.protocol.game.ClientboundSetTimePacket packet,
                                   CallbackInfo ci) {
        ServerStats.onTimePacket(packet.gameTime());
        long locked = dev.i14a.etude.EtudeConfig.get().lockedTimeTicks();
        if (locked >= 0) {
            var minecraft = net.minecraft.client.Minecraft.getInstance();
            if (minecraft.level != null) {
                var updates = new java.util.HashMap<>(packet.clockUpdates());
                updates.replaceAll((holder, state) ->
                        new net.minecraft.world.clock.ClockNetworkState(locked, 0.0f, 0.0f));
                minecraft.level.clockManager().handleUpdates(packet.gameTime(), updates);
            }
            ci.cancel();
        }
    }
}
