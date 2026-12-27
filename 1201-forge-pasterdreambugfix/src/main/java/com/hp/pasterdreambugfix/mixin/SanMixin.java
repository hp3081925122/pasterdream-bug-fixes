package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.GameRules;
import net.pasterdream.world.SanHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

@Mixin(value = SanHelper.class, remap = false)
abstract class SanMixin {
    @Redirect(method = "onPlayerTick", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/GameRules;getInt(Lnet/minecraft/world/level/GameRules$Key;)I"))
    private static int pd$interval(GameRules rules, GameRules.Key<GameRules.IntegerValue> key) {
        int interval = rules.getInt(key);
        return interval > 0 ? interval : 5;
    }

    @Redirect(method = "onPlayerTick", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;removeModifier(Ljava/util/UUID;)V"))
    private static void pd$deferRemoval(AttributeInstance attribute, UUID id) {
        // 等原模组算出新值再决定是否替换，避免重复标脏。
    }

    @Redirect(method = "onPlayerTick", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;addTransientModifier(Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)V"))
    private static void pd$update(AttributeInstance attribute, AttributeModifier next) {
        var current = attribute.getModifier(next.getId());
        if (current != null) {
            if (current.getAmount() == next.getAmount() && current.getOperation() == next.getOperation()
                    && current.getName().equals(next.getName())) return;
            attribute.removeModifier(next.getId());
        }
        attribute.addTransientModifier(next);
    }
}
