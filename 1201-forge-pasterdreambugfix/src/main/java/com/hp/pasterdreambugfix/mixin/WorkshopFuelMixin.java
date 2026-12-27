package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import net.pasterdream.procedures.WorkshopBlastPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorkshopBlastPr0Procedure.class, remap = false)
abstract class WorkshopFuelMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$checkBucket(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!(world instanceof ServerLevel)
                || !(world.getBlockEntity(BlockPos.containing(x, y, z)) instanceof WorkshopBlastBlockEntity furnace)
                || furnace.getItem(2).getCount() != 1) {
            ci.cancel();
            return;
        }
        var returned = furnace.getItem(3);
        if (!returned.isEmpty() && (returned.getCount() >= returned.getMaxStackSize()
                || !ItemStack.isSameItemSameTags(returned, new ItemStack(Items.BUCKET)))) ci.cancel();
    }
}
