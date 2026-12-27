package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.ShadowDungeonPortalPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShadowDungeonPortalPr1Procedure.class, remap = false)
abstract class DungeonCooldownMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$tick(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        ci.cancel();
        if (!(world instanceof ServerLevel level)) return;
        var pos = BlockPos.containing(x, y, z);
        var portal = level.getBlockEntity(pos);
        if (portal == null) return;
        var data = portal.getPersistentData();
        if (!data.getBoolean("cd")) return;
        double seconds = data.getDouble("time") + 1.0;
        boolean finished = seconds >= 1800.0;
        data.putDouble("time", finished ? 0.0 : seconds);
        if (finished) data.putBoolean("cd", false);
        portal.setChanged();
        // 剩余秒数仅由服务端交互提示读取，冷却结束时再同步状态。
        if (finished) {
            var state = portal.getBlockState();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }
}
