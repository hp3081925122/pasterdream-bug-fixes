package com.hp.pasterdreambugfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.WorkshopCauldeonPr0Procedure;
import net.pasterdream.procedures.WorkshopGrindPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {WorkshopCauldeonPr0Procedure.class, WorkshopGrindPr0Procedure.class}, remap = false)
abstract class WorkshopHandMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$serverOnly(LevelAccessor world, double x, double y, double z, Entity user, CallbackInfo ci) {
        if (!(world instanceof ServerLevel)) ci.cancel();
    }
}
