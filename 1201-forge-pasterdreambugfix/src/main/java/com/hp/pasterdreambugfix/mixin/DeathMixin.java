package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.pasterdream.entity.AaroncosLefthand0Entity;
import net.pasterdream.entity.AaroncosRighthand0Entity;
import net.pasterdream.entity.AshBoneWingEntity;
import net.pasterdream.entity.BasaltSnailEntity;
import net.pasterdream.entity.BlackBeetleEntity;
import net.pasterdream.entity.BlackBeetleMotherEntity;
import net.pasterdream.entity.BoneWingEntity;
import net.pasterdream.entity.CrazyTerrorbeakEntity;
import net.pasterdream.entity.FireflyEntity;
import net.pasterdream.entity.FoxFireEntity;
import net.pasterdream.entity.FriendlyGhostEntity;
import net.pasterdream.entity.GoldenFoxEntity;
import net.pasterdream.entity.HealingSpellEntityEntity;
import net.pasterdream.entity.HighvoltageThundercloudEntity;
import net.pasterdream.entity.JellyfishEntity;
import net.pasterdream.entity.MeltdreamCrystalEntityEntity;
import net.pasterdream.entity.ShadowGhostEntity;
import net.pasterdream.entity.ShadowGolemEntity;
import net.pasterdream.entity.ShadowHandEntity;
import net.pasterdream.entity.ShadowMagicballEntity;
import net.pasterdream.entity.ShadowNpc0Entity;
import net.pasterdream.entity.ShadowSquealGhost0Entity;
import net.pasterdream.entity.ShadowSquealGhostEntity;
import net.pasterdream.entity.ShadowTuneTotemEntity;
import net.pasterdream.entity.ShakingCrystalEntity;
import net.pasterdream.entity.SmallStoneSpiritEntity;
import net.pasterdream.entity.TerraswordWaveEntity;
import net.pasterdream.entity.TerrorbeakEntity;
import net.pasterdream.entity.ThundercloudEntity;
import net.pasterdream.entity.WeakenessTerrorbeakEntity;
import net.pasterdream.entity.WindKnightEntity;
import net.pasterdream.procedures.AaroncosLefthandDeathProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        AaroncosLefthand0Entity.class,
        AaroncosRighthand0Entity.class,
        AshBoneWingEntity.class,
        BasaltSnailEntity.class,
        BlackBeetleEntity.class,
        BlackBeetleMotherEntity.class,
        BoneWingEntity.class,
        CrazyTerrorbeakEntity.class,
        FireflyEntity.class,
        FoxFireEntity.class,
        FriendlyGhostEntity.class,
        GoldenFoxEntity.class,
        HealingSpellEntityEntity.class,
        HighvoltageThundercloudEntity.class,
        JellyfishEntity.class,
        MeltdreamCrystalEntityEntity.class,
        ShadowGhostEntity.class,
        ShadowGolemEntity.class,
        ShadowHandEntity.class,
        ShadowMagicballEntity.class,
        ShadowNpc0Entity.class,
        ShadowSquealGhost0Entity.class,
        ShadowSquealGhostEntity.class,
        ShadowTuneTotemEntity.class,
        ShakingCrystalEntity.class,
        SmallStoneSpiritEntity.class,
        TerraswordWaveEntity.class,
        TerrorbeakEntity.class,
        ThundercloudEntity.class,
        WeakenessTerrorbeakEntity.class,
        WindKnightEntity.class
})
abstract class DeathMixin {
    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void pd$death(CallbackInfo ci) {
        ci.cancel();
        LivingEntity entity = (LivingEntity) (Object) this;
        entity.deathTime++;
        if (entity.level().isClientSide || entity.isRemoved()) return;
        // 沿用各自的死亡动画时长，经验由原版死亡结算发放。
        int duration = 20;
        if (entity instanceof HealingSpellEntityEntity
                || entity instanceof ShakingCrystalEntity) duration = 1;
        if (entity instanceof HighvoltageThundercloudEntity
                || entity instanceof JellyfishEntity
                || entity instanceof TerrorbeakEntity
                || entity instanceof ThundercloudEntity
                || entity instanceof WeakenessTerrorbeakEntity) duration = 10;
        if (entity instanceof SmallStoneSpiritEntity) duration = 24;
        if (entity instanceof AaroncosLefthand0Entity
                || entity instanceof AaroncosRighthand0Entity) duration = 40;
        if (entity.deathTime < duration) return;
        entity.level().broadcastEntityEvent(entity, (byte) 60);
        entity.remove(Entity.RemovalReason.KILLED);
        if (entity instanceof AaroncosLefthand0Entity || entity instanceof AaroncosRighthand0Entity) {
            AaroncosLefthandDeathProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        }
    }
}
