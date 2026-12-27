package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.pasterdream.procedures.TerraswordWavePr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TerraswordWavePr1Procedure.class, remap = false)
abstract class WaveInitMixin {
    // 动画由生成方直接写入。保留原有云雾效果，不再读取世界的同名计分项。
    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/procedures/TerraswordWavePr2Procedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private static void pd$skipScore(Entity entity) {}
}
