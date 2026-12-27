package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.ClientPaths;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.client.gui.BlueprintGui0Screen.class,
        net.pasterdream.client.gui.DreamAccumulatorGuiScreen.class,
        net.pasterdream.client.gui.DreamCauldronGuiScreen.class,
        net.pasterdream.client.gui.DreamnotesGui0Screen.class,
        net.pasterdream.client.gui.DyedreamDeskGuiScreen.class,
        net.pasterdream.client.gui.MeltdreamChestGui0Screen.class,
        net.pasterdream.client.gui.ResearchTableGuiScreen.class,
        net.pasterdream.client.gui.ShadowChestGuiScreen.class,
        net.pasterdream.client.gui.ShadowDeskGuiScreen.class,
        net.pasterdream.client.gui.ShadowSelectEndScreen.class,
        net.pasterdream.client.gui.StorageBag0GuiScreen.class,
        net.pasterdream.client.gui.StorageBagGuiScreen.class,
        net.pasterdream.client.gui.WeaponWorkshopGuiScreen.class,
        net.pasterdream.client.gui.WindmoorCrateGuiScreen.class,
        net.pasterdream.client.gui.WorkshopAnvilGuiScreen.class,
        net.pasterdream.client.gui.WorkshopBlastGuiScreen.class,
        net.pasterdream.client.renderer.PinkChickenRenderer.class,
        net.pasterdream.client.renderer.PinkSlimeRenderer.class,
        net.pasterdream.client.renderer.SporeEntityRenderer.class
}, remap = false)
abstract class ScreenPathMixin {
    @Redirect(method = "*", at = @At(value = "NEW", remap = true,
            target = "(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation pd$path(String path) {
        return ClientPaths.screen(path);
    }
}
