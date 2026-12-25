package dev.i14a.etude.mixin;

import dev.i14a.etude.ServerStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleSetTime", at = @At("HEAD"))
    private void etude$serverStats(net.minecraft.network.protocol.game.ClientboundSetTimePacket packet,
                                   CallbackInfo ci) {
        ServerStats.onTimePacket(packet.getGameTime());
    }
}
