package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.block.entity.WeaponWorkshopTileEntity;
import net.pasterdream.block.entity.WorkshopCauldeonBlockEntity;
import net.pasterdream.block.entity.WorkshopGrindBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({WeaponWorkshopTileEntity.class, WorkshopCauldeonBlockEntity.class, WorkshopGrindBlockEntity.class})
abstract class WorkshopOutputMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void pd$input(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        // 第七格为成品，第八格没有界面入口。已有物品仍可取走。
        if (!((Object) this instanceof WeaponWorkshopTileEntity) || slot >= 6) cir.setReturnValue(false);
    }
}
