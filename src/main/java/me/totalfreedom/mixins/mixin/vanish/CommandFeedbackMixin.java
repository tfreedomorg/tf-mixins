package me.totalfreedom.mixins.mixin.vanish;

import me.totalfreedom.mixins.vanish.VanishVisibility;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla shows the result of an op's command to every other op in gray, as
 * "[admin: Killed admin]". On TFM everyone is op, so a vanished admin's vanilla commands would
 * name them to the whole server. Players who can't see whoever ran the command are skipped;
 * the console still logs it.
 */
@Mixin(CommandSourceStack.class)
public abstract class CommandFeedbackMixin
{
    /**
     * The one permission check in the loop over online players, which decides who gets the line.
     */
    @Redirect(
        method = "broadcastToAdmins(Lnet/minecraft/network/chat/Component;)V",
        at = @At(
            value = "INVOKE",
            target = "Lorg/bukkit/craftbukkit/entity/CraftPlayer;hasPermission(Ljava/lang/String;)Z"
        )
    )
    private boolean tfm$skipViewersWhoCantSeeSource(final CraftPlayer recipient, final String permission)
    {
        return recipient.hasPermission(permission)
            && VanishVisibility.canSeeSource(recipient.getHandle(), (CommandSourceStack) (Object) this);
    }
}
