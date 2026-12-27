package com.hp.pasterdreambugfix;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.pasterdream.PasterdreamMod;

public final class StoryProgress {
    private static final String GIFT = "pasterdreambugfix:firstGift";
    private static final String DUE = "pasterdreambugfix:lanternDue";
    private static final ResourceLocation RESONANCE = ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_hide_9");

    private StoryProgress() {}

    private static CompoundTag persisted(Player player) {
        var root = player.getPersistentData();
        if (root.get(Player.PERSISTED_NBT_TAG) instanceof CompoundTag saved) return saved;
        var saved = new CompoundTag();
        root.put(Player.PERSISTED_NBT_TAG, saved);
        return saved;
    }

    public static boolean receivedGift(Player player) {
        var root = player.getPersistentData();
        return root.getBoolean(GIFT) || root.getCompound(Player.PERSISTED_NBT_TAG).getBoolean(GIFT);
    }

    public static void recordGift(Player player) {
        persisted(player).putBoolean(GIFT, true);
        player.getPersistentData().remove(GIFT);
    }

    public static void copyLegacyGift(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().getBoolean(GIFT)) recordGift(event.getEntity());
    }

    public static void scheduleResonance(ServerPlayer player) {
        var data = persisted(player);
        if (data.contains(DUE)) return;
        long due = player.server.overworld().getGameTime() + 100;
        data.putLong(DUE, due);
        schedule(player, due, 100);
    }

    public static void resume(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var root = player.getPersistentData();
        if (root.getBoolean(GIFT)) recordGift(player);
        if (!(root.get(Player.PERSISTED_NBT_TAG) instanceof CompoundTag saved) || !saved.contains(DUE)) return;
        long due = saved.getLong(DUE);
        long remaining = due - player.server.overworld().getGameTime();
        schedule(player, due, (int) Math.max(1, Math.min(100, remaining)));
    }

    private static void schedule(ServerPlayer player, long due, int delay) {
        PasterdreamMod.queueServerWork(delay, () -> {
            if (player.isRemoved()) return;
            var data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            if (data.getLong(DUE) != due) return;
            // 重载数据包后必须重新取得当前进度对象。
            var advancement = player.server.getAdvancements().getAdvancement(RESONANCE);
            data.remove(DUE);
            if (advancement == null) {
                Pasterdreambugfix.LOGGER.debug("Missing lantern advancement for {}", player.getUUID());
                return;
            }
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            if (progress.isDone()) return;
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
            Pasterdreambugfix.LOGGER.debug("Lantern advancement processed for {} at {}", player.getUUID(),
                    player.server.overworld().getGameTime());
        });
    }
}
