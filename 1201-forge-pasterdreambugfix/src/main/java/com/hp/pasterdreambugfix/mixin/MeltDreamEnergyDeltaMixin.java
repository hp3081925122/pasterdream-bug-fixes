package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.pasterdream.capability.MeltDreamEnergyCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MeltDreamEnergyCapability.class, remap = false)
abstract class MeltDreamEnergyDeltaMixin {
    @Inject(method = "addPlayerMeltDreamEnergy", at = @At("HEAD"), cancellable = true)
    private static void pd$applyDelta(Player player, double delta, CallbackInfo ci) {
        ci.cancel();
        if (!(player instanceof ServerPlayer) || delta == 0) return;
        if (!Double.isFinite(delta)) {
            Pasterdreambugfix.LOGGER.debug("Discarded invalid MeltDreamEnergy delta for {}", player.getUUID());
            return;
        }
        var cap = player.getCapability(MeltDreamEnergyCapability.Provider.PLAYER_MELTDREAMENERGY_CAPABILITY).orElse(null);
        if (cap == null) return;
        double before = cap.getMeltDreamEnergy();
        cap.addMeltDreamEnergy(delta);
        // 仅过滤被上下限截断的增量，登录、重生和跨维度的强制同步仍由原模组处理。
        if (cap.getMeltDreamEnergy() != before) MeltDreamEnergyCapability.sync(player);
    }

    @Inject(method = "consumePlayerMeltDreamEnergy", at = @At("HEAD"), cancellable = true)
    private static void pd$consume(Player player, double cost, CallbackInfoReturnable<Boolean> result) {
        if (!Double.isFinite(cost) || cost < 0) {
            Pasterdreambugfix.LOGGER.debug("Discarded invalid energy cost {}", cost);
            result.setReturnValue(false);
            return;
        }
        var cap = player.getCapability(MeltDreamEnergyCapability.Provider.PLAYER_MELTDREAMENERGY_CAPABILITY).orElse(null);
        if (cap == null) {
            result.setReturnValue(false);
            return;
        }
        boolean free = cap.getNoNeedConsume() || player.isCreative();
        boolean enough = cap.getMeltDreamEnergy() >= cost;
        if (!free && enough && cost > 0 && player instanceof ServerPlayer) {
            cap.addMeltDreamEnergy(-cost);
            MeltDreamEnergyCapability.sync(player);
        }
        result.setReturnValue(free || enough);
    }
}
