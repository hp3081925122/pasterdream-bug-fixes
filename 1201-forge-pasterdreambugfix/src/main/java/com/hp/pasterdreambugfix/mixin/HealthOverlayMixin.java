package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.pasterdream.event.PDHUDEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PDHUDEvent.class, remap = false)
abstract class HealthOverlayMixin {
    @Inject(method = "onRenderHUD", at = @At("HEAD"), cancellable = true)
    private static void pd$onlyBefore(RenderGuiOverlayEvent event, CallbackInfo ci) {
        if (!(event instanceof RenderGuiOverlayEvent.Pre)) ci.cancel();
    }
}
