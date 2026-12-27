package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.CloakActivateMessage;
import net.pasterdream.network.TeleportationMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {CloakActivateMessage.class, TeleportationMessage.class}, remap = false)
abstract class KeyActionMixin {
    @Inject(method = "pressAction", at = @At("HEAD"), cancellable = true)
    private static void pd$checkInput(Player player, int type, int duration, CallbackInfo ci) {
        if (player == null || !player.isAlive() || player.isSpectator() || type != 0) ci.cancel();
    }
}
