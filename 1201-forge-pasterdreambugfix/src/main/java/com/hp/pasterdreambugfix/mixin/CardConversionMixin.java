package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.CalleCard6Pr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CalleCard6Pr0Procedure.class, remap = false)
abstract class CardConversionMixin {
    @Inject(method = "lambda$execute$3", at = @At("HEAD"), cancellable = true)
    private static void pd$validate(LevelAccessor world, Entity target, CallbackInfo ci) {
        if (!(world instanceof ServerLevel level) || !target.isAlive() || level.getEntity(target.getUUID()) != target) {
            Pasterdreambugfix.LOGGER.debug("Skipped stale card conversion for {}", target.getUUID());
            ci.cancel();
        }
    }

    @Redirect(method = "lambda$execute$3", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;discard()V"))
    private static void pd$keepUntilSpawn(Entity target) {
        // 生成可能被其他模组取消，先保留原目标。
    }

    @Redirect(method = "lambda$execute$3", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity pd$convert(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason,
                                    LevelAccessor world, Entity target) {
        var villager = type.spawn(level, pos, reason);
        if (villager == null || !villager.isAddedToWorld()) return null;
        target.discard();
        return villager;
    }
}
