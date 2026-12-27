package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.item.GarlandItem;
import net.pasterdream.item.NatureBeltItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(value = {GarlandItem.class, NatureBeltItem.class}, remap = false)
abstract class CurioWearMixin {
    @Inject(method = "curioTick", at = @At("HEAD"), cancellable = true)
    private void pd$serverOnly(SlotContext slot, ItemStack stack, CallbackInfo ci) {
        if (slot.entity().level().isClientSide || stack.isEmpty()) ci.cancel();
    }
}
