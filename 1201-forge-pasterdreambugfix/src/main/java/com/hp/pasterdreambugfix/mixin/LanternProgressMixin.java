package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import com.hp.pasterdreambugfix.StoryProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.block.entity.TwilightLanternTileEntity;
import net.pasterdream.procedures.TwilightLanternPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TwilightLanternPr1Procedure.class, remap = false)
abstract class LanternProgressMixin {
    @Inject(method = "execute", at = @At("TAIL"))
    private static void pd$saveWave(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!(world instanceof ServerLevel level)) return;
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!(level.getBlockEntity(pos) instanceof TwilightLanternTileEntity lantern)) return;
        var data = lantern.getPersistentData();
        if (!data.getBoolean("switch")) return;
        double wave = data.getDouble("number");
        if (!data.contains("pasterdreambugfix:resonance")) {
            // 旧存档已扣过点燃材料，仅按尚未完成的波次补齐剩余时间。
            long ticks = 20L * (130 - Math.max(0, Math.min(130, (int) wave)));
            data.putLong("pasterdreambugfix:resonance", level.getGameTime() + ticks);
            Pasterdreambugfix.LOGGER.debug("Recovered lantern at {} from wave {}, remaining ticks {}", pos, wave, ticks);
        }
        long end = data.getLong("pasterdreambugfix:resonance");
        lantern.setChanged();
        // 区块卸载时波次暂停。即使世界时间已超过终点，也要打完原有波次。
        if (wave < 130) return;
        long remaining = end - level.getGameTime();
        if (remaining > 20) return;
        Runnable finish = () -> {
            if (!level.hasChunkAt(pos.getX(), pos.getZ()) || level.getBlockEntity(pos) != lantern
                    || data.getLong("pasterdreambugfix:resonance") != end || !data.getBoolean("switch")) return;
            Vec3 center = new Vec3(x, y, z);
            // 保留原在场判定和共享范围。结束时、60 刻后分别提示，100 刻后授予进度。
            if (!level.getEntitiesOfClass(Player.class, AABB.ofSize(center, 46, 46, 46), p -> true).isEmpty()) {
                data.putBoolean("key", true);
                for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class,
                        new AABB(center, center).inflate(27), p -> true)) {
                    player.displayClientMessage(Component.literal("§8阴影不再从四周向外涌出，暮影之笼也逐渐归为平静。"), false);
                    PasterdreamMod.queueServerWork(60, () -> {
                        if (player.isRemoved()) return;
                        player.displayClientMessage(Component.literal("§5“躺上去吧，在寂静的夜晚，在这亭笼之下”"), false);
                        player.displayClientMessage(Component.literal("§5已可以与暮影之笼发生共鸣"), true);
                    });
                    StoryProgress.scheduleResonance(player);
                }
            }
            data.putBoolean("switch", false);
            data.remove("pasterdreambugfix:resonance");
            lantern.setChanged();
            var state = lantern.getBlockState();
            level.sendBlockUpdated(pos, state, state, 3);
            Pasterdreambugfix.LOGGER.debug("Lantern ritual finished at {}, resonance={}", pos, data.getBoolean("key"));
        };
        if (remaining <= 0) finish.run();
        else PasterdreamMod.queueServerWork((int) remaining, finish);
    }
}
