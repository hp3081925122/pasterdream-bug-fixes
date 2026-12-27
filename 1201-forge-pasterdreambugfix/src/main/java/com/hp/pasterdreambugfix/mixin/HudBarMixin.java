package com.hp.pasterdreambugfix.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.AaroncosLefthandBossBar.class,
        net.pasterdream.SanTank.class,
        net.pasterdream.MeltdreamenergyTank.class
}, remap = false)
abstract class HudBarMixin {
    @Redirect(method = "randomBarHandler", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableBlend()V"))
    private static void pd$prepare(ForgeGui gui, int width, int height, GuiGraphics graphics) {
        gui.setupOverlayRenderState(true, false);
    }
}
