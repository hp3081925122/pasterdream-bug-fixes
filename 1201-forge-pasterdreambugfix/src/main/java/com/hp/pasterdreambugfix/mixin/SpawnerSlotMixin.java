package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DreamSpawner0BlockEntity.class)
abstract class SpawnerSlotMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void pd$slot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(slot == 0 && stack.getItem() instanceof SpawnEggItem);
    }
}
