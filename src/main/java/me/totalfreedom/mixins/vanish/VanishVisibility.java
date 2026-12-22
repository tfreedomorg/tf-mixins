package me.totalfreedom.mixins.vanish;

import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.bukkit.metadata.MetadataValue;

/**
 * Asks Bukkit whether the player running a command can see an entity. Anything that isn't a
 * player is always visible, and so is everything to a source that isn't a player (console,
 * command blocks, functions), so only commands run by a player ever lose a target.
 */
public final class VanishVisibility
{
    // Set by Sundries's VanishService while vanish applies to a player
    private static final String VANISHED_METADATA = "vanished";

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
