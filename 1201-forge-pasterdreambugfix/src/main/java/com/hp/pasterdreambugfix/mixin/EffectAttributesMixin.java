package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.EffectAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.pasterdream.potion.FlareupBuffMobEffect;
import net.pasterdream.potion.GrailBuffMobEffect;
import net.pasterdream.potion.LethargyBuffMobEffect;
import net.pasterdream.potion.MementoBuffMobEffect;
import net.pasterdream.potion.RapidReactionMobEffect;
import net.pasterdream.potion.SnowVowBuffMobEffect;
import net.pasterdream.potion.TranceBuffMobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FlareupBuffMobEffect.class, GrailBuffMobEffect.class, LethargyBuffMobEffect.class, MementoBuffMobEffect.class,
        RapidReactionMobEffect.class, SnowVowBuffMobEffect.class, TranceBuffMobEffect.class})
abstract class EffectAttributesMixin {
    @Inject(method = "addAttributeModifiers", at = @At("HEAD"), cancellable = true)
    private void pd$apply(LivingEntity entity, AttributeMap attributes, int amplifier, CallbackInfo ci) {
        EffectAttributes.update((MobEffect) (Object) this, entity, true);
        ci.cancel();
    }

    @Inject(method = "removeAttributeModifiers", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/effect/MobEffect;removeAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V"),
            cancellable = true)
    private void pd$remove(LivingEntity entity, AttributeMap attributes, int amplifier, CallbackInfo ci) {
        EffectAttributes.update((MobEffect) (Object) this, entity, false);
        ci.cancel();
    }
}
