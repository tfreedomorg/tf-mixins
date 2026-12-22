package me.totalfreedom.mixins.mixin.vanish;

import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The spectator "teleport to player" packet names its target by UUID, and Paper doesn't check
 * whether the spectator can see it, so a modded client could teleport onto a vanished admin.
 * A target the spectator can't see is treated as not found, the same as an offline player.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class SpectatorTeleportMixin
{
    @Shadow
    public ServerPlayer player;

    /**
     * Returns null for a hidden target, because the handler treats null as "not in this world".
     */
    @Redirect(
        method = "handleTeleportToEntityPacket(Lnet/minecraft/network/protocol/game/ServerboundTeleportToEntityPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/ServerboundTeleportToEntityPacket;getEntity(Lnet/minecraft/server/level/ServerLevel;)Lnet/minecraft/world/entity/Entity;"
        )
    )
    private Entity tfm$skipHiddenTarget(final ServerboundTeleportToEntityPacket packet, final ServerLevel level)
    {
        final Entity target = packet.getEntity(level);
        return target != null && this.player.getBukkitEntity().canSee(target.getBukkitEntity()) ? target : null;
    }
}
