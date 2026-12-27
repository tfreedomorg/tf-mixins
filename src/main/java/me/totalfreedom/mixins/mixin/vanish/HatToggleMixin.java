package me.totalfreedom.mixins.mixin.vanish;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Toggling the hat skin layer sends a tab list update for the player to everyone, which would
 * give a vanished admin's UUID to every client. It goes only to players who can see them, using
 * the broadcast vanilla already has for that.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class HatToggleMixin
{
    @Shadow
    public ServerPlayer player;

    @Redirect(
        method = "handleClientInformation(Lnet/minecraft/network/protocol/common/ServerboundClientInformationPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastAll(Lnet/minecraft/network/protocol/Packet;)V"
        )
    )
    private void tfm$hatToViewers(final PlayerList players, final Packet<?> packet)
    {
        players.broadcastAll(packet, player);
    }
}
