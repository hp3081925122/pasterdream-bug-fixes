package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.BlueprintGui0ButtonMessage;
import net.pasterdream.world.inventory.BlueprintGui0Menu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlueprintGui0ButtonMessage.class, remap = false)
abstract class BlueprintGui0ButtonMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(Player player, int button, int x, int y, int z, CallbackInfo ci) {
        if (player == null || !(player.containerMenu instanceof BlueprintGui0Menu menu)
                || player != menu.entity || player.level() != menu.world || !player.isAlive()
                || menu.x != x || menu.y != y || menu.z != z || !menu.stillValid(player)
                || menu.getBluePrint() == null || button < 1 || button > menu.getBluePrint().getMaxPage()) {
            ci.cancel();
        }
    }
}
