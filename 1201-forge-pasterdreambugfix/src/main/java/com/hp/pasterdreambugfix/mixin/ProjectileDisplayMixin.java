package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.entity.BoneWingFireBallProjectileEntity;
import net.pasterdream.entity.FurySpellProjectileEntity;
import net.pasterdream.entity.HealingSpellProjectileEntity;
import net.pasterdream.entity.IceSpellProjectileEntity;
import net.pasterdream.entity.LightningProjectileEntity;
import net.pasterdream.entity.LightningSpellProjectileEntity;
import net.pasterdream.entity.MoltengoldWandProjectileEntity;
import net.pasterdream.entity.PinkeggProjectileEntity;
import net.pasterdream.entity.PoisonSpellProjectileEntity;
import net.pasterdream.entity.ShadowVortexBookProjectileEntity;
import net.pasterdream.entity.SquealWaveProjectileEntity;
import net.pasterdream.entity.SquealWaveWandProjectileEntity;
import net.pasterdream.entity.StrawberryHeartProjectEntity;
import net.pasterdream.entity.TrueMoltengoldWandProjectileEntity;
import net.pasterdream.entity.TruestMoltengoldWandProjectileEntity;
import net.pasterdream.entity.WhiteSwordRainProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        BoneWingFireBallProjectileEntity.class,
        FurySpellProjectileEntity.class,
        HealingSpellProjectileEntity.class,
        IceSpellProjectileEntity.class,
        LightningProjectileEntity.class,
        LightningSpellProjectileEntity.class,
        MoltengoldWandProjectileEntity.class,
        PinkeggProjectileEntity.class,
        PoisonSpellProjectileEntity.class,
        ShadowVortexBookProjectileEntity.class,
        SquealWaveProjectileEntity.class,
        SquealWaveWandProjectileEntity.class,
        StrawberryHeartProjectEntity.class,
        TrueMoltengoldWandProjectileEntity.class,
        TruestMoltengoldWandProjectileEntity.class,
        WhiteSwordRainProjectileEntity.class
})
abstract class ProjectileDisplayMixin {
    @Inject(method = "getItem", at = @At("RETURN"), cancellable = true)
    private void pd$copyDisplay(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(cir.getReturnValue().copy());
    }
}
