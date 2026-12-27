package com.hp.pasterdreambugfix.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.LoseMind.class,
        net.pasterdream.CloudmistHud.class,
        net.pasterdream.AaroncosLefthandBossBar.class,
        net.pasterdream.SanTank.class,
        net.pasterdream.MeltdreamenergyTank.class
}, remap = false)
abstract class HudSetupMixin {
    @Redirect(method = "lambda$static$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/client/gui/overlay/ForgeGui;setupOverlayRenderState(ZZ)V"))
    private static void pd$defer(ForgeGui gui, boolean blend, boolean depth) {
        // 具体绘制分支负责初始化，隐藏的叠加层不改变渲染状态。
    }
}
