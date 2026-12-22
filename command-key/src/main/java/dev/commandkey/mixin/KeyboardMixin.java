package dev.commandkey.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.commandkey.KeyClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void commandkey$press(long window, int action, KeyEvent event, CallbackInfo callback) {
        if (action == InputConstants.PRESS) KeyClient.runShortcut(window, event.key());
    }
}
