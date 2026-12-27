package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.block.entity.TwilightLanternTileEntity;
import net.pasterdream.procedures.TwilightLanternPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TwilightLanternPr0Procedure.class, remap = false)
abstract class LanternActivationMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/PasterdreamMod;queueServerWork(ILjava/lang/Runnable;)V"))
    private static void pd$start(int delay, Runnable action, LevelAccessor world, double x, double y, double z, Entity player) {
        if (delay != 2600) {
            PasterdreamMod.queueServerWork(delay, action);
            return;
        }
        // 由灯笼自身的每秒刻推进波次，存档退出时不丢失结算任务。
        if (world instanceof ServerLevel level && level.getBlockEntity(BlockPos.containing(x, y, z))
                instanceof TwilightLanternTileEntity lantern) {
            var data = lantern.getPersistentData();
            data.putDouble("number", 0);
            data.putLong("pasterdreambugfix:resonance", level.getGameTime() + delay);
            lantern.setChanged();
        }
    }

}
