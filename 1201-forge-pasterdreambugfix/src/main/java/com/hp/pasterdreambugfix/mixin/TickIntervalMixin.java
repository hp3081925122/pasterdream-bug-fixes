package com.hp.pasterdreambugfix.mixin;

import net.pasterdream.procedures.PlayerTotalTickUpdateProcedure;
import net.pasterdream.world.SanHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {SanHelper.class, PlayerTotalTickUpdateProcedure.class}, remap = false)
abstract class TickIntervalMixin {
    // 两处过程各有一次配置拆箱，分别位于事件和重载入口。
    @Redirect(method = "*", allow = 1, at = @At(value = "INVOKE",
            target = "Ljava/lang/Integer;intValue()I"))
    private static int pd$positiveInterval(Integer configured) {
        return configured > 0 ? configured : 5;
    }
}
