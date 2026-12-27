package com.hp.pasterdreambugfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Comparator;
import java.util.stream.Stream;

@Mixin(value = {
        net.pasterdream.procedures.BlackBeetleMotherPr0Procedure.class
}, remap = false)
abstract class BeetleTargetMixin {
    // 外层遍历所有甲虫，仅内层玩家查询取最近一个。
    @Redirect(method = "*", at = @At(value = "INVOKE", ordinal = 1,
            target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"))
    private static <T> Stream<T> pd$nearest(Stream<T> entries, Comparator<? super T> comparison) {
        return entries.min(comparison).stream();
    }
}
