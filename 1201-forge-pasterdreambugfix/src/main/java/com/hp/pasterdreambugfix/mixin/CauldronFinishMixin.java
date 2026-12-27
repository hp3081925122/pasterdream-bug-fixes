package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.CauldronBatch;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.procedures.DreamCauldronPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DreamCauldronPr1Procedure.class, remap = false)
abstract class CauldronFinishMixin {
    @Redirect(method = "execute", require = 3, at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/PasterdreamMod;queueServerWork(ILjava/lang/Runnable;)V"))
    private static void pd$finish(int delay, Runnable action, LevelAccessor world, double x, double y, double z, Entity entity) {
        var holder = CauldronBatch.holder(world, x, y, z);
        var batch = holder == null ? null : holder.pd$batch();
        if (delay == 60 && batch != null) PasterdreamMod.queueServerWork(delay, () -> batch.finish(action));
        else PasterdreamMod.queueServerWork(delay, action);
    }
}
