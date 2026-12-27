package com.hp.pasterdreambugfix.mixin;

import net.pasterdream.procedures.FondillusionBuffPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = FondillusionBuffPr0Procedure.class, remap = false)
abstract class WindJourneyEntryMixin {
    // 高速飞行可能一刻越过整个入口。仅移除上限，原过程仍检查主世界、306 高度和两项进度。
    @ModifyConstant(method = "execute", constant = @Constant(doubleValue = 310.0))
    private static double pd$removeCeiling(double ceiling) {
        return Double.POSITIVE_INFINITY;
    }

    // 原来超过 310 时云雾归零，不能让未解锁的玩家在高空一直被遮挡。
    @ModifyArg(method = "execute", index = 1, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lnet/minecraft/nbt/CompoundTag;putDouble(Ljava/lang/String;D)V"))
    private static double pd$keepFogRange(double percent) {
        return percent > 100.0 ? 0.0 : percent;
    }
}
