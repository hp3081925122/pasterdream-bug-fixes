package com.hp.pasterdreambugfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Comparator;
import java.util.stream.Stream;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosHandBloodlockProcedure.class,
        net.pasterdream.procedures.AaroncosLefthandTickBossbarProcedure.class,
        net.pasterdream.procedures.GuardBlockPr0Procedure.class,
        net.pasterdream.procedures.GuardCrystalPr0Procedure.class,
        net.pasterdream.procedures.QymDoll0Pr1Procedure.class,
        net.pasterdream.procedures.RestrainmoveBlockPr0Procedure.class,
        net.pasterdream.procedures.ShadowBrazierPr1Procedure.class,
        net.pasterdream.procedures.SnowVowHeadPr0Procedure.class,
        net.pasterdream.procedures.PoisonSpellPr0Procedure.class
}, remap = false)
abstract class AreaOrderMixin {
    // 这些过程为每个目标独立施加相同效果或显示提示，遍历全部目标，不依赖距离次序。
    @Redirect(method = "*", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"))
    private static <T> Stream<T> pd$skipSort(Stream<T> entries, Comparator<? super T> comparison) {
        return entries;
    }
}
