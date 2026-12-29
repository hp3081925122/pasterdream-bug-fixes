package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import com.hp.pasterdreambugfix.WorldStructureState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import net.pasterdream.procedures.GenerateWorldPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GenerateWorldPr0Procedure.class, remap = false)
abstract class WorldLoadMixin {
    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;)V",
            at = @At("HEAD"), cancellable = true)
    private static void pd$generateOnServer(Event event, LevelAccessor world, CallbackInfo ci) {
        // 客户端预览世界可能尚未绑定委托对象，连查询地表高度也不安全。
        if (!(world instanceof ServerLevel level)) {
            ci.cancel();
            return;
        }
        // 按维度持久化固定世界结构生成状态，避免每次进档重复放置 8.5 万方块并覆盖灯笼与玩家建筑。
        if (Pasterdreambugfix.worldStructuresOnce()) {
            WorldStructureState.handleLoad(level);
            ci.cancel();
        }
    }
}
