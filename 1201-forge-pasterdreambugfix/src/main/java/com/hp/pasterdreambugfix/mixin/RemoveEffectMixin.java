package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.EffectState;
import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.procedures.ArmorBuffPr0Procedure;
import net.pasterdream.procedures.ArmorBuffPr1Procedure;
import net.pasterdream.procedures.GoldenrodTeaBuffPr0Procedure;
import net.pasterdream.procedures.GrailBuffPr2Procedure;
import net.pasterdream.procedures.RestrainmoveBlockBuffPr0Procedure;
import net.pasterdream.procedures.ShadowIntrudePr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {ArmorBuffPr0Procedure.class, ArmorBuffPr1Procedure.class,
        GoldenrodTeaBuffPr0Procedure.class, GrailBuffPr2Procedure.class,
        RestrainmoveBlockBuffPr0Procedure.class, ShadowIntrudePr0Procedure.class}, remap = false)
abstract class RemoveEffectMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/LivingEntity;removeEffect(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private static boolean pd$deferRemoval(LivingEntity entity, MobEffect effect) {
        if (entity.level().isClientSide) return false;
        var active = entity.getEffect(effect);
        if (active == null) return false;
        var state = (EffectState) active;
        boolean armor = effect == MobEffects.HEALTH_BOOST;
        if (armor && !state.pd$armorBoost()) return false;
        int revision = state.pd$revision();
        // 同一实例会原地升级或续期。自然倒计时不改变版本。
        PasterdreamMod.queueServerWork(1, () -> {
            if (entity.isRemoved() || entity.getEffect(effect) != active) return;
            if (state.pd$revision() != revision || armor && (!state.pd$armorBoost() || EffectState.hasArmorEffect(entity))) {
                Pasterdreambugfix.LOGGER.debug("Skipped stale effect removal for {} on {}", effect, entity.getUUID());
                return;
            }
            entity.removeEffect(effect);
        });
        return true;
    }
}
