package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.EffectState;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.procedures.HealthboostArmorPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = HealthboostArmorPr0Procedure.class, remap = false)
abstract class ArmorHealthMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private static boolean pd$applyAfterTick(LivingEntity entity, MobEffectInstance boost) {
        // 原回调在遍历药水时执行。结算前再次确认套装效果仍在，避免清除后重新加回。
        PasterdreamMod.queueServerWork(1, () -> {
            if (entity.isAlive() && !entity.hasEffect(boost.getEffect())
                    && EffectState.hasArmorEffect(entity)) {
                ((EffectState) boost).pd$markArmorBoost();
                entity.addEffect(boost);
            }
        });
        return true;
    }
}
