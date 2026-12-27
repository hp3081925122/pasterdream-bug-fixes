package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.DeferredRules;
import net.minecraft.world.level.GameRules;
import net.pasterdream.init.PasterdreamModGameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PasterdreamModGameRules.class, remap = false)
abstract class DeferredRulesMixin {
    @Redirect(method = "<clinit>", require = 7, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/GameRules;register(Ljava/lang/String;Lnet/minecraft/world/level/GameRules$Category;Lnet/minecraft/world/level/GameRules$Type;)Lnet/minecraft/world/level/GameRules$Key;"))
    private static <T extends GameRules.Value<T>> GameRules.Key<T> pd$queue(String id, GameRules.Category category,
                                                                         GameRules.Type<T> type) {
        return DeferredRules.defer(id, category, type);
    }
}
