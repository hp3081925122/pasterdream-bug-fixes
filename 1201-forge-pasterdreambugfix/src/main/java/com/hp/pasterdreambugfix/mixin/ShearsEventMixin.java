package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.event.level.BlockEvent;
import net.pasterdream.event.BlocksEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlocksEvent.class, remap = false)
abstract class ShearsEventMixin {
    @Inject(method = "onBlockBreakByPlayerEvent", at = @At("HEAD"), cancellable = true)
    private static void pd$waitForDrops(BlockEvent.BreakEvent event, CallbackInfo ci) {
        // 等方块实际破坏并计算完掉落后再补，避免被其他模组取消破坏后仍产出物品。
        ci.cancel();
    }
}
