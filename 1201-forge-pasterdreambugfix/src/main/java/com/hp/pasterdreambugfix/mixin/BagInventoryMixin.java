package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.item.StorageBag0Item;
import net.pasterdream.item.StorageBagItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {"net.pasterdream.item.inventory.StorageBagInventoryCapability$1",
        "net.pasterdream.item.inventory.StorageBag0InventoryCapability$1"}, remap = false)
abstract class BagInventoryMixin {
    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true)
    private void pd$rejectBag(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof StorageBagItem || stack.getItem() instanceof StorageBag0Item) {
            cir.setReturnValue(false);
        }
    }
}
