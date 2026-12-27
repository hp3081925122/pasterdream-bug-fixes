package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.WeaponWorkshopGuiButtonMessage;
import net.pasterdream.world.inventory.WeaponWorkshopGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WeaponWorkshopGuiButtonMessage.class, remap = false)
abstract class WeaponWorkshopGuiButtonMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(Player player, int button, int x, int y, int z, CallbackInfo ci) {
        if (player == null || player.level().isClientSide || button != 0 || !(player.containerMenu instanceof WeaponWorkshopGuiMenu menu)
                || player != menu.entity || player.level() != menu.world || !player.isAlive()
                || menu.x != x || menu.y != y || menu.z != z || !menu.stillValid(player)
                || !menu.world.getBlockState(new net.minecraft.core.BlockPos(x, y, z))
                        .is(net.pasterdream.init.PasterdreamModBlocks.WEAPON_WORKSHOP.get())
                || player.distanceToSqr(x + 0.5, y + 0.5, z + 0.5) > 64.0) {
            ci.cancel();
        }
    }
}
