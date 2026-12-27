package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.configuration.PasterdreamConfigCommonConfiguration;
import net.pasterdream.procedures.Fire0NecklacePr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Fire0NecklacePr0Procedure.class, remap = false)
abstract class FireNecklaceMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$curioTick(LevelAccessor world, double x, double y, double z, Entity wearer, CallbackInfo ci) {
        if (world.isClientSide() || !(wearer instanceof LivingEntity living)) {
            ci.cancel();
        } else if (PasterdreamConfigCommonConfiguration.BAN_FIRE_NECKLACE.get()) {
            // 禁用提示维持一秒一次，避免每刻向同一玩家发包。
            if (living.tickCount % 20 != 0) ci.cancel();
        } else if (!Pasterdreambugfix.FIRE_TRAIL.get()) {
            if (living.isOnFire()) living.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 2, 0, false, false));
            ci.cancel();
        }
    }
}
