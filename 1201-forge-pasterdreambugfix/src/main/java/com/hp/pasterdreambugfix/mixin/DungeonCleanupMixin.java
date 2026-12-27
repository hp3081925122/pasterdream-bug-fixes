package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.ShadowDungeonPortalPr2Procedure.class
}, remap = false)
abstract class DungeonCleanupMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;discard()V"))
    private static void pd$keepPlayers(Entity entity) {
        if (!(entity instanceof Player)) entity.discard();
    }
}
