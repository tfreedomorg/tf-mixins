package me.totalfreedom.mixins.mixin.vanish;

import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * "X/Y players sleeping" counts every player in the world who isn't a spectator, so a vanished
 * admin would make the total one higher than anyone can see. They're counted like a spectator
 * instead: not in the total and not as sleeping.
 */
@Mixin(SleepStatus.class)
public abstract class SleepStatusMixin
{
    @Redirect(
        method = "update(Ljava/util/List;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"
        )
    )
    private boolean tfm$skipVanishedSleepers(final ServerPlayer player)
    {
        return player.isSpectator() || VanishVisibility.isVanished(player);
    }
}
