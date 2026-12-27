package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.block.entity.DreamAccumulatorTileEntity;
import net.pasterdream.init.PasterdreamModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DreamAccumulatorTileEntity.class)
abstract class AccumulatorInputMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void pd$input(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(slot == 1 && stack.is(PasterdreamModItems.SORBENT.get()));
    }
}
