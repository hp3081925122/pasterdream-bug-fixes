package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.BottleFill;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.pasterdream.item.ElixirBottleItem;
import net.pasterdream.item.GlassjarItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ElixirBottleItem.class, GlassjarItem.class})
abstract class BottleUseMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void pd$fill(Level world, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> result) {
        result.setReturnValue(BottleFill.fill(player, hand) ? InteractionResultHolder.success(player.getItemInHand(hand))
                : InteractionResultHolder.pass(player.getItemInHand(hand)));
    }
}
