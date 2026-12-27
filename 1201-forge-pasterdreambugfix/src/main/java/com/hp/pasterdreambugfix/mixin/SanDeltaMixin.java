package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.pasterdream.capability.SanCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SanCapability.class, remap = false)
abstract class SanDeltaMixin {
    @Inject(method = "addPlayerSan", at = @At("HEAD"), cancellable = true)
    private static void pd$applyDelta(Player player, double delta, CallbackInfo ci) {
        ci.cancel();
        if (!(player instanceof ServerPlayer) || delta == 0) return;
        if (!Double.isFinite(delta)) {
            Pasterdreambugfix.LOGGER.debug("Discarded invalid San delta for {}", player.getUUID());
            return;
        }
        var cap = player.getCapability(SanCapability.Provider.PLAYER_SAN_CAPABILITY).orElse(null);
        if (cap == null) return;
        double before = cap.getSanValue();
        cap.addSanValue(delta);
        // 仅过滤被上下限截断的增量，登录、重生和跨维度的强制同步仍由原模组处理。
        if (cap.getSanValue() != before) SanCapability.syncOnlyValue(player);
    }
}
