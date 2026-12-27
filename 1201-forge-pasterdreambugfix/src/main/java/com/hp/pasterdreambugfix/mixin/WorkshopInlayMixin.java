package com.hp.pasterdreambugfix.mixin;

import net.pasterdream.procedures.WeaponWorkshopGuiPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = WeaponWorkshopGuiPr0Procedure.class, remap = false)
abstract class WorkshopInlayMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/PasterdreamMod;queueServerWork(ILjava/lang/Runnable;)V"))
    private static void pd$finishCraft(int delay, Runnable inlay) {
        // 产出与镶嵌连续结算，避免取走成品后再消耗强化石。
        inlay.run();
    }
}
