package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.MeltdreamChestLootsPr0Procedure;
import net.pasterdream.procedures.MeltdreamChestPr2Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MeltdreamChestPr2Procedure.class, remap = false)
abstract class MeltdreamChestLoot2Mixin {
    // 0.4.2 移除了二阶融梦宝箱对稀有掉落过程的调用，此处在吐出物品前按原逻辑补回。
    @Inject(method = "lambda$execute$5", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/procedures/MeltdreamChestPr4Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private static void pd$restoreTier2Loot(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (Pasterdreambugfix.restoreMeltdreamChestLoot()) {
            MeltdreamChestLootsPr0Procedure.execute(world, x, y, z);
        }
    }
}
