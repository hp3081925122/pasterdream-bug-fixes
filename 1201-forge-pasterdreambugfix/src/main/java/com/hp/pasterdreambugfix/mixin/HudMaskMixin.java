package com.hp.pasterdreambugfix.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = {
        net.pasterdream.LoseMind.class,
        net.pasterdream.CloudmistHud.class
}, remap = false)
abstract class HudMaskMixin {
    @Unique private static String pd$section;

    @Redirect(method = "randomBarHandler", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V"))
    private static void pd$delayProfile(ProfilerFiller profiler, String name) {
        pd$section = name;
    }

    @Redirect(method = "randomBarHandler", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableDepthTest()V"))
    private static void pd$begin(ForgeGui gui, int width, int height, GuiGraphics graphics) {
        gui.setupOverlayRenderState(true, false);
        Minecraft.getInstance().getProfiler().push(pd$section);
    }

    @Redirect(method = "randomBarHandler", at = @At(value = "INVOKE", remap = true,
            target = "Lcom/mojang/blaze3d/vertex/Tesselator;end()V"))
    private static void pd$finish(Tesselator tessellator) {
        try {
            tessellator.end();
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
            Minecraft.getInstance().getProfiler().pop();
        }
    }
}
