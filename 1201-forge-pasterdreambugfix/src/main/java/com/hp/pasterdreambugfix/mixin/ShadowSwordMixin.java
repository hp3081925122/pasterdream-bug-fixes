package com.hp.pasterdreambugfix.mixin;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.hp.pasterdreambugfix.PasterdreambugfixTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.pasterdream.capability.SanCapability;
import net.pasterdream.item.ShadowSwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(ShadowSwordItem.class)
abstract class ShadowSwordMixin {
    @Shadow(remap = false) private static UUID uuid;

    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true)
    private void pd$san(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        ci.cancel();
        if (level.isClientSide()) return;
        if (!selected || !SanCapability.IsSanCheckSystem()) {
            stack.removeTagKey("san");
            return;
        }
        var cap = entity.getCapability(SanCapability.Provider.PLAYER_SAN_CAPABILITY).orElse(null);
        double value = cap == null ? 100 : cap.getSanValue();
        var tag = PasterdreambugfixTags.read(stack);
        double last = tag.getDouble("san");
        // 常规变化仍按原阈值同步，补上初次持剑及到达或离开上下限的变化。
        if (!tag.contains("san") || Math.abs(last - value) > 1
                || last != value && (value == 0 || last == 0 || value == 100 || last == 100)) {
            stack.getOrCreateTag().putDouble("san", value);
        }
    }

    @Redirect(method = "getAttributeModifiers", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag pd$read(ItemStack stack) {
        return PasterdreambugfixTags.read(stack);
    }

    @Inject(method = "getAttributeModifiers", remap = false, at = @At("RETURN"), cancellable = true)
    private void pd$zero(EquipmentSlot slot, ItemStack stack,
                         CallbackInfoReturnable<Multimap<Attribute, AttributeModifier>> result) {
        var tag = stack.getTag();
        if (slot != EquipmentSlot.MAINHAND || tag == null || !tag.contains("san", 99) || tag.getDouble("san") != 0) return;
        result.setReturnValue(ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(result.getReturnValue())
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(uuid, "pasterdream.shadowsword.attack_speed", 0.5, AttributeModifier.Operation.MULTIPLY_BASE))
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(uuid, "pasterdream.shadowsword.attack_damage", 0.75, AttributeModifier.Operation.MULTIPLY_BASE))
                .build());
    }
}
