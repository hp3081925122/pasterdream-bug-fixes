package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.WorkshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.WorkshopAnvilPr1Procedure;
import net.pasterdream.procedures.WorkshopBlastPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {WorkshopBlastPr1Procedure.class, WorkshopAnvilPr1Procedure.class}, remap = false)
abstract class WorkshopTickMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$check(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!WorkshopJob.advance(world, BlockPos.containing(x, y, z))) ci.cancel();
    }

    @Inject(method = "execute", at = @At("RETURN"))
    private static void pd$save(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        WorkshopJob.afterStep(world.getBlockEntity(BlockPos.containing(x, y, z)));
    }
}
