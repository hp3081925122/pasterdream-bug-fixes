package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.pasterdream.world.inventory.BlueprintGui0Menu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.pasterdream.procedures.Blueprint0Pr0Procedure",
        "net.pasterdream.procedures.Blueprint1Pr0Procedure"}, remap = false)
abstract class LegacyBlueprintMixin {
    // 旧图纸每刻写入展示槽位。研究台等菜单也实现了 Supplier，但并没有图纸的 25 格。
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$updateBlueprintOnly(Entity entity, CallbackInfo ci) {
        if (!(entity instanceof Player player) || !(player.containerMenu instanceof BlueprintGui0Menu)) ci.cancel();
    }
}
