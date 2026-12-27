package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.procedures.DreamAccumulatorGuiPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamAccumulatorGuiPr0Procedure.class, remap = false)
abstract class AccumulatorNoteMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$giveOnServer(Entity entity, CallbackInfo ci) {
        if (entity == null || entity.level().isClientSide) ci.cancel();
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/player/Inventory;contains(Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean pd$hasNote(Inventory inventory, ItemStack note) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(note.getItem())) return true;
        }
        return false;
    }
}
