package me.totalfreedom.mixins.mixin.vanish;

import java.util.List;
import java.util.function.Predicate;
import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Leaves players out of vanilla selectors and names when the player running the command can't
 * see them, so a vanished admin can't be found with @p, @a, @r, @e, a name, or a UUID.
 */
@Mixin(EntitySelector.class)
public abstract class EntitySelectorMixin
{
    @Shadow
    private Predicate<Entity> getPredicate(final Vec3 position, final AABB box, final FeatureFlagSet features)
    {
        throw new AssertionError();
    }

    /**
     * Adds the check to the selector's own filter, which runs before sorting and limiting, so @p
     * and @r pick from the players the sender can see instead of coming up empty.
     */
    @Redirect(
        method = {"findEntities", "findPlayers"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/commands/arguments/selector/EntitySelector;getPredicate(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/flag/FeatureFlagSet;)Ljava/util/function/Predicate;"
        )
    )
    private Predicate<Entity> tfm$skipHiddenPlayers(
        final EntitySelector selector,
        final Vec3 position,
        final AABB box,
        final FeatureFlagSet features,
        final CommandSourceStack source
    )
    {
        return getPredicate(position, box, features).and(entity -> VanishVisibility.canSee(source, entity));
    }

    /**
     * Exact names and UUIDs bypass the selector's filter, so the results are checked again here.
     */
    @Inject(method = "findEntities", at = @At("RETURN"), cancellable = true)
    private void tfm$hideFromEntities(final CommandSourceStack source, final CallbackInfoReturnable<List<? extends Entity>> cir)
    {
        cir.setReturnValue(VanishVisibility.visibleTo(source, cir.getReturnValue()));
    }

    @Inject(method = "findPlayers", at = @At("RETURN"), cancellable = true)
    private void tfm$hideFromPlayers(final CommandSourceStack source, final CallbackInfoReturnable<List<ServerPlayer>> cir)
    {
        cir.setReturnValue(VanishVisibility.visibleTo(source, cir.getReturnValue()));
    }
}
