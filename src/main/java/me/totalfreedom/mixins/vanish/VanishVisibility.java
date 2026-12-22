package me.totalfreedom.mixins.vanish;

import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Asks Bukkit whether the player running a command can see an entity. Anything that isn't a
 * player is always visible, and so is everything to a source that isn't a player (console,
 * command blocks, functions), so only commands run by a player ever lose a target.
 */
public final class VanishVisibility
{
    private VanishVisibility() {}

    public static boolean canSee(final CommandSourceStack source, final Entity target)
    {
        return !(source.getEntity() instanceof ServerPlayer viewer)
            || !(target instanceof ServerPlayer player)
            || viewer.getBukkitEntity().canSee(player.getBukkitEntity());
    }

    public static <T extends Entity> List<T> visibleTo(final CommandSourceStack source, final List<T> found)
    {
        return found.stream()
                    .filter(entity -> canSee(source, entity))
                    .toList();
    }
}
