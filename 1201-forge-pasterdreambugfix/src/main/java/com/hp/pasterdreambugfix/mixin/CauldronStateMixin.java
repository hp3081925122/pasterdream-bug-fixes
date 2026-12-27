package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.CauldronBatch;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DreamCauldronTileEntity.class)
abstract class CauldronStateMixin implements CauldronBatch.Holder {
    @Unique private CauldronBatch pd$current;

    @Override public CauldronBatch pd$batch() { return pd$current; }
    @Override public void pd$batch(CauldronBatch value) { pd$current = value; }

    // 和菜单保持一致，退桶槽及成品槽只允许取出。
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void pd$protectOutputs(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (slot == 5 || slot == 6) result.setReturnValue(false);
    }
}
