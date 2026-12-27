package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterdreambugfixTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.client.ClientEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ClientEvent.class, remap = false)
abstract class CastTagMixin {
    @Redirect(method = "*", allow = 1, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag pd$read(ItemStack stack) {
        return PasterdreambugfixTags.read(stack);
    }
}
