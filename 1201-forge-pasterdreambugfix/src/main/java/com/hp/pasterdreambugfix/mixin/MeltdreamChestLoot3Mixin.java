package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.MeltdreamChestLootsPr1Procedure;
import net.pasterdream.procedures.MeltdreamChestPr3Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MeltdreamChestPr3Procedure.class, remap = false)
abstract class MeltdreamChestLoot3Mixin {
    // 0.4.2 移除了三阶融梦宝箱对顶级稀有掉落过程的调用，此处在吐出物品前按原逻辑补回。
    @Inject(method = "lambda$execute$6", at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/procedures/MeltdreamChestPr4Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private static void pd$restoreTier3Loot(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (Pasterdreambugfix.restoreMeltdreamChestLoot()) {
            MeltdreamChestLootsPr1Procedure.execute(world, x, y, z);
        }
    }
}
