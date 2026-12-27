package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.pasterdream.entity.HighvoltageThundercloudEntity;
import net.pasterdream.entity.LightningProjectileEntity;
import net.pasterdream.entity.ThundercloudEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ThundercloudEntity.class, HighvoltageThundercloudEntity.class})
abstract class ThundercloudRetaliationMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void pd$preventLightningChain(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        // 原模组先反击再判断雷击免疫，必须在反击前拦截。
        if (source.is(DamageTypes.LIGHTNING_BOLT)) {
            cir.setReturnValue(false);
            return;
        }

        if (!(source.getDirectEntity() instanceof LightningProjectileEntity bolt)) return;
        // 两种雷云生成的雷电弹都没有设置发射者，原版会把弹体自身记为攻击者。
        Entity attacker = source.getEntity();
        if (attacker == bolt || attacker == null || attacker instanceof ThundercloudEntity
                || attacker instanceof HighvoltageThundercloudEntity) {
            Pasterdreambugfix.LOGGER.debug("Blocked thundercloud retaliation from lightning projectile {}", bolt.getId());
            cir.setReturnValue(false);
        }
    }
}
