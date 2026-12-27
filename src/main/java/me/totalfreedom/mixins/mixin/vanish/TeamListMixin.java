package me.totalfreedom.mixins.mixin.vanish;

import java.util.Collection;
import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.TeamCommand;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TFM keeps each online player in their rank's team, so /team list would show a vanished admin
 * as online. Members the source can't see are left out of the list and the count.
 */
@Mixin(TeamCommand.class)
public abstract class TeamListMixin
{
    @Redirect(
        method = "listMembers(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/world/scores/PlayerTeam;)I",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/scores/PlayerTeam;getPlayers()Ljava/util/Collection;"
        )
    )
    private static Collection<String> tfm$hideVanishedMembers(final PlayerTeam team, final CommandSourceStack source,
                                                              final PlayerTeam listed)
    {
        return VanishVisibility.visibleNames(source, team.getPlayers());
    }
}
