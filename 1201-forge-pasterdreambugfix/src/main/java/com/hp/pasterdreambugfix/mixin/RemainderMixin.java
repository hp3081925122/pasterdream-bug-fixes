package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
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
import net.pasterdream.item.PliersItem;
import net.pasterdream.item.PliersItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
        PliersItem.class
}, remap = false)
abstract class RemainderMixin {
    @Inject(method = "getCraftingRemainingItem", at = @At("HEAD"), cancellable = true)
    private void pd$preserve(ItemStack source, CallbackInfoReturnable<ItemStack> cir) {
        var result = source.copyWithCount(1);
        if (result.getItem() instanceof PliersItem && result.isDamageableItem()) {
            result.setDamageValue(result.getDamageValue() + 1);
            if (result.getDamageValue() >= result.getMaxDamage()) result = ItemStack.EMPTY;
        }
        cir.setReturnValue(result);
    }
}
