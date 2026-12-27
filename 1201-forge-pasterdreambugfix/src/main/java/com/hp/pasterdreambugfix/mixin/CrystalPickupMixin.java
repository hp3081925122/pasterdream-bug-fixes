package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.MeltdreamCrystalBlockPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MeltdreamCrystalBlockPr0Procedure.class, remap = false)
abstract class CrystalPickupMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$once(LevelAccessor world, double x, double y, double z, Entity crystal, CallbackInfo ci) {
        if (world.isClientSide() || crystal == null || !crystal.isAlive()) ci.cancel();
    }
}
