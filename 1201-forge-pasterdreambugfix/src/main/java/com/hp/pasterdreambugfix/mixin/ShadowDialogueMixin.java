package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import com.hp.pasterdreambugfix.StoryProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.procedures.ShadowNpc0Pr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;

@Mixin(value = ShadowNpc0Pr0Procedure.class, remap = false)
abstract class ShadowDialogueMixin {
    // 正在对话只属于本次连接。每个地牢的无名按玩家记录已经讲过的章节。
    @Unique private static final Set<ServerPlayer> pd$speaking = Collections.newSetFromMap(new WeakHashMap<>());

    @Unique
    private static int pd$stage(ServerPlayer player) {
        for (int i = 0; i <= 5; i++) {
            var advancement = player.server.getAdvancements().getAdvancement(
                    ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_shadow_npc_" + i));
            if (advancement == null) return -1;
            if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) return i;
        }
        return -1;
    }

    @Unique
    private static boolean pd$available(CompoundTag data, ServerPlayer player, int stage) {
        if (stage < 0 || player.isRemoved() || pd$speaking.contains(player)) return false;
        int previous = data.getInt("pasterdreambugfix:dialogue/" + player.getStringUUID());
        // 对话已结束则保留原有的一次性限制。断线时尚未发放该章节，可以重听。
        return previous == 0 || previous == stage + 1;
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/nbt/CompoundTag;getBoolean(Ljava/lang/String;)Z"))
    private static boolean pd$busy(CompoundTag data, String key, LevelAccessor world, double x, double y,
            double z, Entity npc, Entity source) {
        return !(source instanceof ServerPlayer player) || !pd$available(data, player, pd$stage(player));
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/nbt/CompoundTag;putBoolean(Ljava/lang/String;Z)V"))
    private static void pd$deferLock(CompoundTag data, String key, boolean value) {
        // 参加者在原过程确定听众时一起登记，不能提前锁住整个实体。
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<Entity> pd$group(LevelAccessor world, Class<Entity> type, AABB area, Predicate<Entity> filter,
            LevelAccessor original, double x, double y, double z, Entity npc, Entity source) {
        int stage = pd$stage((ServerPlayer) source);
        var data = npc.getPersistentData();
        var listeners = world.getEntitiesOfClass(type, area, entity -> entity instanceof ServerPlayer player
                && filter.test(entity) && pd$available(data, player, stage) && pd$stage(player) == stage);
        // 第三段之后必须在主世界完成暗影入侵。原过程在此期间只会重复第三段。
        int duration = switch (stage) {
            case 0 -> 560;
            case 1 -> 600;
            case 2, 3 -> 160;
            case 4 -> 500;
            case 5 -> 260;
            default -> throw new IllegalStateException("Invalid dialogue stage " + stage);
        };
        for (Entity listener : listeners) {
            ServerPlayer player = (ServerPlayer) listener;
            data.putInt("pasterdreambugfix:dialogue/" + player.getStringUUID(), stage == 3 ? 3 : stage + 1);
            pd$speaking.add(player);
            PasterdreamMod.queueServerWork(duration + 1, () -> pd$speaking.remove(player));
        }
        Pasterdreambugfix.LOGGER.debug("Shadow dialogue stage {} started for {} players", stage, listeners.size());
        return listeners;
    }

    @Inject(method = {"lambda$execute$14", "lambda$execute$32", "lambda$execute$39", "lambda$execute$54",
            "lambda$execute$63"}, at = @At("HEAD"), cancellable = true)
    private static void pd$activeListener(Entity entity, CallbackInfo ci) {
        if (entity.isRemoved()) ci.cancel();
    }

    // 见面礼比第一段进度提前八秒出现，重听时不能重复发放。
    @Inject(method = "lambda$execute$10", at = @At("HEAD"), cancellable = true)
    private static void pd$firstGift(Entity entity, LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!(entity instanceof ServerPlayer player) || player.isRemoved() || StoryProgress.receivedGift(player)) ci.cancel();
    }

    @Redirect(method = "lambda$execute$10", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean pd$recordGift(ServerLevel level, Entity gift, Entity listener, LevelAccessor world,
                                         double x, double y, double z) {
        boolean added = level.addFreshEntity(gift);
        if (added) StoryProgress.recordGift((ServerPlayer) listener);
        Pasterdreambugfix.LOGGER.debug("First shadow gift for {} added={}", listener.getUUID(), added);
        return added;
    }

    @Inject(method = "lambda$execute$38", at = @At("HEAD"), cancellable = true)
    private static void pd$activeTraveler(Entity entity, LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (entity.isRemoved()) ci.cancel();
    }
}
