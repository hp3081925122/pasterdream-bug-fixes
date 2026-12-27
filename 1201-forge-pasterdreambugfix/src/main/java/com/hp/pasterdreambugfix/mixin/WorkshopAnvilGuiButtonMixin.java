package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.WorkshopAnvilGuiButtonMessage;
import net.pasterdream.world.inventory.WorkshopAnvilGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorkshopAnvilGuiButtonMessage.class, remap = false)
abstract class WorkshopAnvilGuiButtonMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(Player player, int button, int x, int y, int z, CallbackInfo ci) {
        if (player == null || player.level().isClientSide() || button < 0 || button > 5
                || !(player.containerMenu instanceof WorkshopAnvilGuiMenu menu)
                || player != menu.entity || player.level() != menu.world || !player.isAlive()
                || menu.x != x || menu.y != y || menu.z != z || !menu.stillValid(player)
                || player.distanceToSqr(x + 0.5, y + 0.5, z + 0.5) > 64.0) {
            ci.cancel();
            return;
        }
        var machine = menu.world.getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
        if (!(machine instanceof net.pasterdream.block.entity.WorkshopAnvilBlockEntity anvil)
                || button != 0 && !anvil.getItem(1).isEmpty()) {
            ci.cancel();
        }
    }
}
