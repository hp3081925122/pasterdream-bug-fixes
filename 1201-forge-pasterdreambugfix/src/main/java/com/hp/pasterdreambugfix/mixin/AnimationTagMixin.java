package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterdreambugfixTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.init.ArmorAnimationFactory;
import net.pasterdream.init.ItemAnimationFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {ItemAnimationFactory.class, ArmorAnimationFactory.class}, remap = false)
abstract class AnimationTagMixin {
    @Redirect(method = {"animatedItems", "animatedArmors"}, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag pd$readAnimation(ItemStack stack) {
        // 唯一写入路径在读到非空动画名后才进入，此时已有真实标签。
        return PasterdreambugfixTags.animation(stack);
    }
}
