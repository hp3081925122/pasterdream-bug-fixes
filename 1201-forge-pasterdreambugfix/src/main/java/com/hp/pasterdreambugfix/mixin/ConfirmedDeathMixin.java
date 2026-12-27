package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.pasterdream.entity.AaroncosLefthand0Entity;
import net.pasterdream.entity.CrazyTerrorbeakEntity;
import net.pasterdream.entity.HighvoltageThundercloudEntity;
import net.pasterdream.entity.SmallStoneSpiritEntity;
import net.pasterdream.entity.TerrorbeakEntity;
import net.pasterdream.entity.WeakenessTerrorbeakEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        AaroncosLefthand0Entity.class,
        CrazyTerrorbeakEntity.class,
        HighvoltageThundercloudEntity.class,
        SmallStoneSpiritEntity.class,
        TerrorbeakEntity.class,
        WeakenessTerrorbeakEntity.class
})
abstract class ConfirmedDeathMixin extends Monster {
    protected ConfirmedDeathMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void pd$once(DamageSource damage, CallbackInfo ci) {
        if (dead) ci.cancel();
    }

    @Inject(method = "die", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/monster/Monster;die(Lnet/minecraft/world/damagesource/DamageSource;)V"),
            cancellable = true)
    private void pd$confirmed(DamageSource damage, CallbackInfo ci) {
        // Forge 允许其他模组取消死亡，原版仅在接受死亡后才写入标记。
        if (!dead || level().isClientSide) ci.cancel();
    }
}
