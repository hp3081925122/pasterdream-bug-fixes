package com.hp.pasterdreambugfix.mixin;

import net.pasterdream.world.inventory.WeaponWorkshopGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WeaponWorkshopGuiMenu.class, remap = false)
abstract class WorkshopSlotMixin {
    @Inject(method = "slotChanged", at = @At("HEAD"), cancellable = true)
    private void pd$skipInlayMessage(int slot, int change, int meta, CallbackInfo ci) {
        // 镶嵌已经在本次锻造中完成，客户端无需再次请求消耗强化石。
        ci.cancel();
    }
}
