package dev.commandkey.mixin;

import dev.commandkey.KeyClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class UseKeyMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void commandkey$use(CallbackInfo callback) {
        if (KeyClient.tryUse()) callback.cancel();
    }
}
