package me.totalfreedom.mixins.mixin.vanish;

import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every mob that looks at, follows, or targets a player picks them through this check: heads
 * turning toward a player, animals following someone holding food, villagers and piglins
 * watching, hostile mobs choosing a target. A vanished admin fails it, the same as a spectator,
 * so no mob gives away where they are.
 */
@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin
{
    /**
     * At RETURN rather than HEAD, so the vanish lookup only runs for a player who has already
     * passed the range and line-of-sight checks. This method runs constantly for every mob.
     */
    @Inject(
        method = "test(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z",
        at = @At("RETURN"),
        cancellable = true
    )
    private void tfm$ignoreVanished(final ServerLevel level, final LivingEntity viewer, final LivingEntity target,
                                    final CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValueZ() && VanishVisibility.isVanished(target))
            cir.setReturnValue(false);
    }
}
