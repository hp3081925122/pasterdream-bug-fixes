package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.BlueprintPages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.pasterdream.client.gui.BlueprintGui0Screen;
import net.pasterdream.event.BluePrintLoader;
import net.pasterdream.world.inventory.BlueprintGui0Menu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BlueprintGui0Screen.class, remap = false)
abstract class BlueprintScreenMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/event/BluePrintLoader$BluePrint;getMaxPage()I"))
    private int pd$pageCount(BluePrintLoader.BluePrint local, BlueprintGui0Menu menu, Inventory inventory, Component title) {
        return ((BlueprintPages) menu).pd$pageCount();
    }
}
