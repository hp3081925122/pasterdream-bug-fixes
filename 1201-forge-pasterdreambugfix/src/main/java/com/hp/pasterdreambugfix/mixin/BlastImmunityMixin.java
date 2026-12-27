package com.hp.pasterdreambugfix.mixin;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.pasterdream.entity.FoxFireEntity;
import net.pasterdream.entity.GoldenFoxEntity;
import net.pasterdream.entity.HealingSpellEntityEntity;
import net.pasterdream.entity.MeltdreamCrystalEntityEntity;
import net.pasterdream.entity.ShakingCrystalEntity;
import net.pasterdream.entity.TerraswordWaveEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        FoxFireEntity.class,
        GoldenFoxEntity.class,
        HealingSpellEntityEntity.class,
        MeltdreamCrystalEntityEntity.class,
        ShakingCrystalEntity.class,
        TerraswordWaveEntity.class
})
abstract class BlastImmunityMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void pd$blast(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) cir.setReturnValue(false);
    }
}
