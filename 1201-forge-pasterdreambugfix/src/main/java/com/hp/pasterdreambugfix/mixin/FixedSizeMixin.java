package com.hp.pasterdreambugfix.mixin;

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
import net.pasterdream.entity.FurySpellEntityEntity;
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
import net.pasterdream.entity.TerraswordWaveEntity;
import net.pasterdream.entity.TerrorbeakEntity;
import net.pasterdream.entity.ThundercloudEntity;
import net.pasterdream.entity.WeakenessTerrorbeakEntity;
import net.pasterdream.entity.WindKnightEntity;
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
        FurySpellEntityEntity.class,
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
        TerraswordWaveEntity.class,
        TerrorbeakEntity.class,
        ThundercloudEntity.class,
        WeakenessTerrorbeakEntity.class,
        WindKnightEntity.class
})
abstract class FixedSizeMixin {
    // 调用的所有者是各自的实体类，同时匹配开发环境和生产环境的方法名。
    @Inject(method = "baseTick", at = {
            @At(value = "INVOKE", target = "refreshDimensions()V", remap = false),
            @At(value = "INVOKE", target = "m_6210_()V", remap = false)
    }, cancellable = true, allow = 1)
    private void pd$skipConstantRefresh(CallbackInfo ci) {
        // 此处在各实体原有过程之后，是方法的最后一句。
        ci.cancel();
    }
}
