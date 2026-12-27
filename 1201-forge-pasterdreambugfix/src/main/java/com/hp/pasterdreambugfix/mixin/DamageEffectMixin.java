package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.pasterdream.event.PDEntityEvent;
import net.pasterdream.init.PasterdreamModMobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PDEntityEvent.class, remap = false)
abstract class DamageEffectMixin {
    @Inject(method = "onEntityDamage", at = @At("HEAD"), cancellable = true)
    private static void pd$bypass(LivingDamageEvent event, CallbackInfo ci) {
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getAmount() <= 0) ci.cancel();
    }

    @Redirect(method = "onEntityDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/event/entity/living/LivingDamageEvent;setAmount(F)V"))
    private static void pd$vulnerability(LivingDamageEvent event, float ignored) {
        var effect = event.getEntity().getEffect(PasterdreamModMobEffects.VULNERABILITY_BUFF.get());
        if (effect == null) return;
        float base = event.getAmount();
        event.setAmount(base * (1.0F + 0.1F * (effect.getAmplifier() + 1)));
        Pasterdreambugfix.LOGGER.debug("Vulnerability changed damage from {} to {}", base, event.getAmount());
    }
}
