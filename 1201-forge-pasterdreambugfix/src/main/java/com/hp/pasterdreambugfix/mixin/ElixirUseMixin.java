package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.BottleFill;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.pasterdream.item.ElixirBottleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ElixirBottleItem.class)
abstract class ElixirUseMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void pd$fill(UseOnContext context, CallbackInfoReturnable<InteractionResult> result) {
        result.setReturnValue(BottleFill.fill(context.getPlayer(), context.getHand()) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
