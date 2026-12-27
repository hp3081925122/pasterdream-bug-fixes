package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.pasterdream.procedures.PlayerRightclickBlockProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerRightclickBlockProcedure.class, remap = false)
abstract class LogInteractionMixin {
    @Inject(method = "onRightClickBlock", at = @At("HEAD"), cancellable = true)
    private static void pd$stripThroughToolAction(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        // 由 Forge 去皮事件返回结果，工具负责音效、挥手和正确手位的耐久。
        ci.cancel();
    }
}
