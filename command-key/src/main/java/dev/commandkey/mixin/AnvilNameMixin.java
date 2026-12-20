package dev.commandkey.mixin;

import dev.commandkey.Bindings;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AnvilScreen.class)
abstract class AnvilNameMixin {
    // Change the input before vanilla computes both the preview and rename packet.
    @ModifyVariable(method = "onNameChanged", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String commandkey$name(String typed) {
        AnvilScreen screen = (AnvilScreen) (Object) this;
        return Bindings.anvilName(screen.getMenu().getSlot(0).getItem(), typed);
    }
}
