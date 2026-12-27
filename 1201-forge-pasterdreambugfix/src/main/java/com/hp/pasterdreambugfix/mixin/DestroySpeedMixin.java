package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.pasterdream.item.BoneWingFireBallItem;
import net.pasterdream.item.FurySpellItem;
import net.pasterdream.item.HealingSpellItem;
import net.pasterdream.item.IceSpellItem;
import net.pasterdream.item.LightningSpellItem;
import net.pasterdream.item.MoltengoldWandItem;
import net.pasterdream.item.PinkeggItem;
import net.pasterdream.item.PoisonSpellItem;
import net.pasterdream.item.ShadowVortexBookItem;
import net.pasterdream.item.SquealWaveItem;
import net.pasterdream.item.SquealWaveWandItem;
import net.pasterdream.item.TrueMoltengoldWandItem;
import net.pasterdream.item.TruestMoltengoldWandItem;
import net.pasterdream.item.WhiteSwordRainItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        BoneWingFireBallItem.class,
        FurySpellItem.class,
        HealingSpellItem.class,
        IceSpellItem.class,
        LightningSpellItem.class,
        MoltengoldWandItem.class,
        PinkeggItem.class,
        PoisonSpellItem.class,
        ShadowVortexBookItem.class,
        SquealWaveItem.class,
        SquealWaveWandItem.class,
        TrueMoltengoldWandItem.class,
        TruestMoltengoldWandItem.class,
        WhiteSwordRainItem.class
})
abstract class DestroySpeedMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void pd$normalSpeed(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
        if (cir.getReturnValueF() == 0.0F) cir.setReturnValue(1.0F);
    }
}
