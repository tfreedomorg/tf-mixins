package me.totalfreedom.mixins.mixin.vanish;

import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Leaves vanished players out of the opener count of chests, barrels, and ender chests, the way
 * vanilla leaves out spectators, so opening one plays no lid animation or sound and sends no
 * redstone or sculk signal. The inventory itself still opens and can be edited.
 */
@Mixin(ContainerOpenersCounter.class)
public abstract class ContainerOpenersCounterMixin
{
    @Inject(method = "incrementOpeners", at = @At("HEAD"), cancellable = true)
    private void tfm$silentOpen(
        final LivingEntity user,
        final Level level,
        final BlockPos pos,
        final BlockState state,
        final double range,
        final CallbackInfo ci
    )
    {
        if (VanishVisibility.isVanished(user))
            ci.cancel();
    }

    /**
     * Skipped as well, so a vanished player closing the container doesn't take away the count
     * of a visible player who still has it open.
     */
    @Inject(method = "decrementOpeners", at = @At("HEAD"), cancellable = true)
    private void tfm$silentClose(
        final LivingEntity user,
        final Level level,
        final BlockPos pos,
        final BlockState state,
        final CallbackInfo ci
    )
    {
        if (VanishVisibility.isVanished(user))
            ci.cancel();
    }

    /**
     * The counter recounts its openers every few ticks while it is open, and would otherwise
     * count the vanished player again and open the lid.
     */
    @Inject(method = "hasContainerOpen", at = @At("HEAD"), cancellable = true)
    private void tfm$skipVanishedOpener(final Entity entity, final BlockPos pos, final CallbackInfoReturnable<Boolean> cir)
    {
        if (VanishVisibility.isVanished(entity))
            cir.setReturnValue(false);
    }
}
