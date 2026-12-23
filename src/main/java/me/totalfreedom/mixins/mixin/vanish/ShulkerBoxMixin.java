package me.totalfreedom.mixins.mixin.vanish;

import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shulker boxes keep their own opener count instead of using the shared counter, so vanished
 * players are left out of it here, again the way vanilla leaves out spectators.
 */
@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxMixin
{
    @Inject(method = "startOpen", at = @At("HEAD"), cancellable = true)
    private void tfm$silentOpen(final ContainerUser user, final CallbackInfo ci)
    {
        if (VanishVisibility.isVanished(user.getLivingEntity()))
            ci.cancel();
    }

    @Inject(method = "stopOpen", at = @At("HEAD"), cancellable = true)
    private void tfm$silentClose(final ContainerUser user, final CallbackInfo ci)
    {
        if (VanishVisibility.isVanished(user.getLivingEntity()))
            ci.cancel();
    }
}
