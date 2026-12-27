package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.pasterdream.procedures.BlackBeetleMotherPr0Procedure;
import net.pasterdream.procedures.InsandBuffPr0Procedure;
import net.pasterdream.procedures.ShadowSquealGhost0Pr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {BlackBeetleMotherPr0Procedure.class, InsandBuffPr0Procedure.class,
        ShadowSquealGhost0Pr0Procedure.class}, remap = false)
abstract class SummonLimitMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"))
    private static Entity pd$bounded(EntityType<?> type, ServerLevel level, BlockPos pos, MobSpawnType reason) {
        int limit = Pasterdreambugfix.SUMMON_LIMIT.get();
        if (limit == 0) return type.spawn(level, pos, reason);
        String tag = type == net.pasterdream.init.PasterdreamModEntities.BLACK_BEETLE.get() ? "pasterdreambugfix:beetles"
                : type == net.pasterdream.init.PasterdreamModEntities.SHADOW_GHOST.get()
                || type == net.pasterdream.init.PasterdreamModEntities.SHADOW_SQUEAL_GHOST.get()
                ? "pasterdreambugfix:ghosts" : "pasterdreambugfix:insanity";
        // 只在真正尝试召唤时统计本过程生成的存活个体，不消耗自然刷怪和固定波次的名额。
        if (level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(16),
                mob -> mob.isAlive() && mob.getTags().contains(tag)).size() >= limit) {
            Pasterdreambugfix.LOGGER.debug("Skipped {} summon at {} due to cap {}", tag, pos, limit);
            return null;
        }
        Entity summoned = type.spawn(level, pos, reason);
        if (summoned != null) summoned.addTag(tag);
        return summoned;
    }
}
