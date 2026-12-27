package me.totalfreedom.mixins.vanish;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;

/**
 * Asks Bukkit whether whoever ran a command can see an entity. Anything that isn't a player is
 * always visible. A sender that isn't a player sees everyone except vanished players, whom only
 * the console and RCON see, so signs, lecterns, text displays, and command blocks can't reveal them.
 */
public final class VanishVisibility
{
    // Set by Sundries's VanishService while vanish applies to a player
    private static final String VANISHED_METADATA = "vanished";

    private VanishVisibility() {}

    public static boolean canSee(final CommandSourceStack source, final Entity target)
    {
        if (!(target instanceof ServerPlayer player))
            return true;

        // The sender, not the source entity, so text resolved by signs, lecterns, and text displays
        // can't see a vanished player, and /execute as keeps the eyes of whoever ran it
        final CommandSender sender = source.getBukkitSender();
        if (sender instanceof Player viewer)
            return viewer.canSee(player.getBukkitEntity());

        return !isVanished(player)
            || sender instanceof ConsoleCommandSender
            || sender instanceof RemoteConsoleCommandSender;
    }

    public static <T extends Entity> List<T> visibleTo(final CommandSourceStack source, final List<T> found)
    {
        return found.stream()
                    .filter(entity -> canSee(source, entity))
                    .toList();
    }

    /**
     * Whether {@code viewer} may see who ran a command. Lets vanilla's gray "[admin: ...]"
     * feedback skip players who can't see a vanished admin. A source that isn't a player is
     * always visible.
     */
    public static boolean canSeeSource(final ServerPlayer viewer, final CommandSourceStack source)
    {
        return !(source.getEntity() instanceof ServerPlayer actor)
            || viewer.getBukkitEntity().canSee(actor.getBukkitEntity());
    }

    /**
     * Drops the names of online players {@code source} can't see, for lists such as team members
     * that store names rather than entities. Names of offline players are kept.
     */
    public static List<String> visibleNames(final CommandSourceStack source, final Collection<String> names)
    {
        return names.stream()
                    .filter(name -> Optional.ofNullable(source.getServer().getPlayerList().getPlayerByName(name))
                                            .map(player -> canSee(source, player))
                                            .orElse(true))
                    .toList();
    }

    /**
     * Whether Sundries has vanished this player, read from the {@code vanished} metadata it sets.
     */
    public static boolean isVanished(final Entity entity)
    {
        return entity instanceof ServerPlayer player
            && player.getBukkitEntity()
                     .getMetadata(VANISHED_METADATA)
                     .stream()
                     .anyMatch(MetadataValue::asBoolean);
    }
}
