package com.hp.pasterdreambugfix.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemStackHandler;
import net.pasterdream.item.Dreamnotes0Item;
import net.pasterdream.item.Dreamnotes10Item;
import net.pasterdream.item.Dreamnotes11Item;
import net.pasterdream.item.Dreamnotes12Item;
import net.pasterdream.item.Dreamnotes13Item;
import net.pasterdream.item.Dreamnotes14Item;
import net.pasterdream.item.Dreamnotes1Item;
import net.pasterdream.item.Dreamnotes2Item;
import net.pasterdream.item.Dreamnotes3Item;
import net.pasterdream.item.Dreamnotes4Item;
import net.pasterdream.item.Dreamnotes5Item;
import net.pasterdream.item.Dreamnotes6Item;
import net.pasterdream.item.Dreamnotes7Item;
import net.pasterdream.item.Dreamnotes8Item;
import net.pasterdream.item.Dreamnotes9Item;
import net.pasterdream.item.StorageBag0Item;
import net.pasterdream.item.StorageBagItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        Dreamnotes0Item.class,
        Dreamnotes10Item.class,
        Dreamnotes11Item.class,
        Dreamnotes12Item.class,
        Dreamnotes13Item.class,
        Dreamnotes14Item.class,
        Dreamnotes1Item.class,
        Dreamnotes2Item.class,
        Dreamnotes3Item.class,
        Dreamnotes4Item.class,
        Dreamnotes5Item.class,
        Dreamnotes6Item.class,
        Dreamnotes7Item.class,
        Dreamnotes8Item.class,
        Dreamnotes9Item.class,
        StorageBag0Item.class,
        StorageBagItem.class
}, remap = false)
abstract class PortableTagMixin {
    @Redirect(method = "getShareTag", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag pd$copyForWire(ItemStack stack) {
        return stack.getTag() == null ? new CompoundTag() : stack.getTag().copy();
    }

    @Inject(method = "readShareTag", at = @At("HEAD"), cancellable = true)
    private void pd$checkInventory(ItemStack stack, CompoundTag tag, CallbackInfo ci) {
        if (tag == null || !(tag.get("Inventory") instanceof CompoundTag contents)) {
            stack.setTag(tag);
            ci.cancel();
            return;
        }
        // 固定容量的处理器覆写了空的 setSize，原反序列化不会清掉本次未发送的槽。
        var clean = tag.copy();
        clean.remove("Inventory");
        stack.setTag(clean.isEmpty() ? null : clean);
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
            if (handler instanceof ItemStackHandler items) {
                for (int slot = 0; slot < items.getSlots(); slot++) items.setStackInSlot(slot, ItemStack.EMPTY);
                items.deserializeNBT(contents);
            }
        });
        ci.cancel();
    }
}
