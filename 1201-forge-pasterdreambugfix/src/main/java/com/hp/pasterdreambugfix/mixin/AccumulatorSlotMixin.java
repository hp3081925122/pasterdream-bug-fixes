package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.procedures.DreamAccumulatorPr1Procedure;
import net.pasterdream.world.inventory.DreamAccumulatorGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamAccumulatorGuiMenu.class, remap = false)
abstract class AccumulatorSlotMixin {
    @Inject(method = "slotChanged", at = @At("HEAD"), cancellable = true)
    private void pd$onTake(int slot, int change, int meta, CallbackInfo ci) {
        ci.cancel();
        var menu = (DreamAccumulatorGuiMenu) (Object) this;
        // 快速移动也会调用一次取出回调，不再从快速合成回调重复清零与播放音效。
        if (slot != 0 || change != 1 || menu.world.isClientSide || menu.entity.containerMenu != menu
                || !menu.stillValid(menu.entity)) return;
        var pos = new BlockPos(menu.x, menu.y, menu.z);
        if (!menu.world.getBlockState(pos).is(PasterdreamModBlocks.DREAM_ACCUMULATOR.get())) return;
        DreamAccumulatorPr1Procedure.execute(menu.world, menu.x, menu.y, menu.z);
        var block = menu.world.getBlockEntity(pos);
        if (block != null) block.setChanged();
    }
}
