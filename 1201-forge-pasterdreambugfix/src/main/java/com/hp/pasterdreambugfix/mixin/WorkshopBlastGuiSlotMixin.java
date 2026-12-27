package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.WorkshopBlastGuiSlotMessage;
import net.pasterdream.world.inventory.WorkshopBlastGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorkshopBlastGuiSlotMessage.class, remap = false)
abstract class WorkshopBlastGuiSlotMixin {
    @Inject(method = "handleSlotAction", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(Player player, int slot, int change, int meta, int x, int y, int z, CallbackInfo ci) {
        if (player == null || player.level().isClientSide() || slot != 2 || change != 0 || meta != 0
                || !(player.containerMenu instanceof WorkshopBlastGuiMenu menu)
                || player != menu.entity || player.level() != menu.world || !player.isAlive()
                || menu.x != x || menu.y != y || menu.z != z || !menu.stillValid(player)
                || player.distanceToSqr(x + 0.5, y + 0.5, z + 0.5) > 64.0) {
            ci.cancel();
        }
    }
}
