package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.pasterdream.item.inventory.StorageBag0InventoryCapability;
import net.pasterdream.item.inventory.StorageBagInventoryCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {StorageBagInventoryCapability.class, StorageBag0InventoryCapability.class}, remap = false)
abstract class ClientBagDropMixin {
    @Inject(method = "onItemDropped", at = @At("HEAD"), cancellable = true)
    private static void pd$letServerValidate(ItemTossEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
