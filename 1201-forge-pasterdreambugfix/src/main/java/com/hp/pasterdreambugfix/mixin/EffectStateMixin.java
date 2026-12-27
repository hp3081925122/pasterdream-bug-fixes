package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.EffectState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
abstract class EffectStateMixin implements EffectState {
    @Unique private static final String pd$armorKey = "pasterdreambugfix:armorBoost";
    @Unique private int pd$version;
    @Unique private boolean pd$owned;

    @Shadow abstract void setDetailsFrom(MobEffectInstance other);
    @Shadow private MobEffectInstance hiddenEffect;

    @Override public int pd$revision() {
        if (pd$version == 0) pd$version = 1;
        return pd$version;
    }
    @Override public boolean pd$armorBoost() { return pd$owned; }
    @Override public void pd$markArmorBoost() { pd$owned = true; }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void pd$incoming(MobEffectInstance incoming, CallbackInfoReturnable<Boolean> result) {
        if (pd$owned && incoming.getEffect() == MobEffects.HEALTH_BOOST
                && !((EffectState) incoming).pd$armorBoost()) {
            // 套装提供的是补位效果。让外部效果接管，避免长达 120 万刻的旧效果进入隐藏链。
            setDetailsFrom(incoming);
            hiddenEffect = ((EffectStateMixin) (Object) incoming).hiddenEffect;
            result.setReturnValue(true);
        }
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void pd$updated(MobEffectInstance incoming, CallbackInfoReturnable<Boolean> result) {
        if (pd$version == 0) return;
        // 低等级长效药水可能只变更隐藏链，原方法此时会返回 false。
        var current = (MobEffectInstance) (Object) this;
        if (result.getReturnValueZ() || (!current.isInfiniteDuration()
                && (incoming.isInfiniteDuration() || incoming.getDuration() > current.getDuration()))) pd$version++;
    }

    @Inject(method = "setDetailsFrom", at = @At("TAIL"))
    private void pd$copy(MobEffectInstance other, CallbackInfo ci) {
        pd$owned = ((EffectState) other).pd$armorBoost();
        if (pd$version != 0) pd$version++;
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void pd$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> result) {
        if (pd$owned) result.getReturnValue().putBoolean(pd$armorKey, true);
    }

    @Inject(method = "loadSpecifiedEffect", at = @At("RETURN"))
    private static void pd$load(MobEffect effect, CompoundTag tag, CallbackInfoReturnable<MobEffectInstance> result) {
        if (effect == MobEffects.HEALTH_BOOST && tag.getBoolean(pd$armorKey)) {
            ((EffectState) result.getReturnValue()).pd$markArmorBoost();
        }
    }
}
