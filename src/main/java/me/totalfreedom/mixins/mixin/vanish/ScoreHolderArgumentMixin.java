package me.totalfreedom.mixins.mixin.vanish;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * /team and /scoreboard take a plain name or UUID as well as a selector. An online player's name
 * comes back with its real capitalization, and a UUID comes back as the player's name, so either
 * would show that a vanished admin is online. A vanished player the source can't see is looked up
 * as if they were offline. Both lookups return null for "not found", as vanilla's do.
 */
@Mixin(ScoreHolderArgument.class)
public abstract class ScoreHolderArgumentMixin
{
    @Redirect(
        method = "lambda$parse$3(Ljava/lang/String;Ljava/util/List;Lnet/minecraft/commands/CommandSourceStack;Ljava/util/function/Supplier;)Ljava/util/Collection;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;getPlayerByName(Ljava/lang/String;)Lnet/minecraft/server/level/ServerPlayer;"
        )
    )
    private static ServerPlayer tfm$hideVanishedByName(final PlayerList players, final String name,
                                                       final String typed, final List<?> offline,
                                                       final CommandSourceStack source, final Supplier<?> wildcard)
    {
        final ServerPlayer player = players.getPlayerByName(name);
        return player != null && VanishVisibility.canSee(source, player) ? player : null;
    }

    @Redirect(
        method = "lambda$parse$2(Ljava/util/UUID;Ljava/util/List;Lnet/minecraft/commands/CommandSourceStack;Ljava/util/function/Supplier;)Ljava/util/Collection;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getEntity(Ljava/util/UUID;)Lnet/minecraft/world/entity/Entity;"
        )
    )
    private static Entity tfm$hideVanishedByUuid(final ServerLevel level, final UUID id,
                                                 final UUID typed, final List<?> offline,
                                                 final CommandSourceStack source, final Supplier<?> wildcard)
    {
        final Entity entity = level.getEntity(id);
        return entity != null && VanishVisibility.canSee(source, entity) ? entity : null;
    }
}
