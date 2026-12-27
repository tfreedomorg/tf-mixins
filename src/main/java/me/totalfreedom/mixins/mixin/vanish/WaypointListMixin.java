package me.totalfreedom.mixins.mixin.vanish;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.WaypointCommand;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Every player is a waypoint, so /waypoint list would name a vanished admin. Paper already keeps
 * them off the locator bar itself; this keeps them out of the list too.
 */
@Mixin(WaypointCommand.class)
public abstract class WaypointListMixin
{
    @Redirect(
        method = "listWaypoints(Lnet/minecraft/commands/CommandSourceStack;)I",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/waypoints/ServerWaypointManager;transmitters()Ljava/util/Set;"
        )
    )
    private static Set<WaypointTransmitter> tfm$hideVanishedWaypoints(final ServerWaypointManager manager,
                                                                      final CommandSourceStack source)
    {
        return manager.transmitters()
                      .stream()
                      .filter(transmitter -> !(transmitter instanceof Entity entity)
                              || VanishVisibility.canSee(source, entity))
                      .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
