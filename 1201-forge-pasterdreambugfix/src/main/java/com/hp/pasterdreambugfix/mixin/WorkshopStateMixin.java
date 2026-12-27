package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.WorkshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.pasterdream.block.entity.WorkshopAnvilBlockEntity;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({WorkshopAnvilBlockEntity.class, WorkshopBlastBlockEntity.class})
abstract class WorkshopStateMixin implements WorkshopJob {
    @Unique private ItemStack pd$pending = ItemStack.EMPTY;

    @Override public ItemStack pd$workpiece() { return pd$pending; }
    @Override public void pd$workpiece(ItemStack stack) { pd$pending = stack; }

    @Inject(method = "load", at = @At("TAIL"))
    private void pd$load(CompoundTag tag, CallbackInfo ci) {
        pd$pending = tag.contains(KEY) ? ItemStack.of(tag.getCompound(KEY)) : ItemStack.EMPTY;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void pd$save(CompoundTag tag, CallbackInfo ci) {
        if (!pd$pending.isEmpty()) tag.put(KEY, pd$pending.save(new CompoundTag()));
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void pd$outputs(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof WorkshopBlastBlockEntity) {
            if (slot >= 3 || (slot == 2 && !stack.is(Items.LAVA_BUCKET))) cir.setReturnValue(false);
        } else if (slot == 1) {
            cir.setReturnValue(false);
        }
    }
}
