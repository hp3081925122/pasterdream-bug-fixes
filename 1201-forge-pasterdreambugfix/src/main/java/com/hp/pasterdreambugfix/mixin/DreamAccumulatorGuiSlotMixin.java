package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.pasterdream.network.DreamAccumulatorGuiSlotMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamAccumulatorGuiSlotMessage.class, remap = false)
abstract class DreamAccumulatorGuiSlotMixin {
    @Inject(method = "handleSlotAction", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(Player player, int slot, int change, int meta, int x, int y, int z, CallbackInfo ci) {
        // 结算已移至服务端的实际操作，保留原网络编号并忽略旧客户端的槽位通知。
        ci.cancel();
    }
}
