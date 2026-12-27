package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterdreambugfixTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.pasterdream.capability.SanCapability;
import net.pasterdream.item.ShadowBreathItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(value = ShadowBreathItem.class, remap = false)
abstract class ShadowBreathMixin {
    @Shadow private static String name;

    @Inject(method = "curioTick", at = @At("HEAD"), cancellable = true)
    private void pd$tier(SlotContext context, ItemStack stack, CallbackInfo ci) {
        ci.cancel();
        if (!(context.entity() instanceof ServerPlayer player)) return;
        var cap = player.getCapability(SanCapability.Provider.PLAYER_SAN_CAPABILITY).orElse(null);
        double san = cap == null ? 100 : cap.getSanValue();
        int tier = san <= 20 ? 3 : san <= 40 ? 2 : san <= 60 ? 1 : 0;
        if (tier == 0) stack.removeTagKey(name);
        else if (PasterdreambugfixTags.read(stack).getInt(name) != tier) stack.getOrCreateTag().putInt(name, tier);
    }

    @Redirect(method = "getAttributeModifiers", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag pd$read(ItemStack stack) {
        return PasterdreambugfixTags.read(stack);
    }

    @Redirect(method = "getAttributeModifiers", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/nbt/CompoundTag;getInt(Ljava/lang/String;)I"))
    private int pd$level(CompoundTag tag, String ignored) {
        int tier = tag.getInt(name);
        return tier >= 1 && tier <= 3 ? tier : 0;
    }
}
