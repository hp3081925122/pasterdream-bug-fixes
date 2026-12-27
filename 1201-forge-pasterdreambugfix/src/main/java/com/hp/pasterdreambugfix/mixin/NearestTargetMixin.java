package com.hp.pasterdreambugfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Comparator;
import java.util.stream.Stream;

@Mixin(value = {
        net.pasterdream.procedures.Flower16Pr0Procedure.class,
        net.pasterdream.procedures.AaroncosRighthandSkillMagicballProcedure.class
}, remap = false)
abstract class NearestTargetMixin {
    // 所有调用紧接着取第一项，保留距离相同时的原始遍历顺序。
    @Redirect(method = "*", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"))
    private static <T> Stream<T> pd$nearest(Stream<T> entries, Comparator<? super T> comparison) {
        return entries.min(comparison).stream();
    }
}
