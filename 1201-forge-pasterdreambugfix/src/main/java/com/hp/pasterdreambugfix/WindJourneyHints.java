package com.hp.pasterdreambugfix;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.pasterdream.init.PasterdreamModMobEffects;

import java.util.Map;
import java.util.WeakHashMap;

final class WindJourneyHints {
    private static final ResourceLocation CRACK = ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_a_0");
    private static final ResourceLocation DREAM = ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_b_0");
    private static final ResourceLocation WINGS = ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_hide_16");
    private static final Map<ServerPlayer, WindJourneyHints> VISITS = new WeakHashMap<>();

    private String lastHint;
    private int lastSeen;
    private int lastShown;

    static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 20 != 0 || player.getY() < 306 || player.level().dimension() != Level.OVERWORLD
                || !player.isAlive() || player.isSpectator()) return;

        // 普通高空飞行不提示。已读完两篇前置的玩家才会收到迷梦状态的提示。
        if (!player.hasEffect(PasterdreamModMobEffects.FONDILLUSION_BUFF.get())) {
            if (done(player, WINGS) && done(player, DREAM)) {
                show(player, "soup", "风之旅途需要迷梦效果，请食用奇异炖菜");
            }
        } else if (!done(player, DREAM)) {
            if (done(player, CRACK)) show(player, "dream", "前往风之旅途，请先阅读寻梦者笔记《染梦世界》");
            else show(player, "crack", "请依次阅读寻梦者笔记《染梦裂隙》和《染梦世界》");
        } else if (!done(player, WINGS)) {
            show(player, "wings", "前往风之旅途，请阅读寻梦者笔记《无翼鸟也有展翅的梦》");
        }
    }

    private static boolean done(ServerPlayer player, ResourceLocation id) {
        var advancement = player.server.getAdvancements().getAdvancement(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static void show(ServerPlayer player, String hint, String fallback) {
        var visit = VISITS.computeIfAbsent(player, ignored -> new WindJourneyHints());
        int now = player.tickCount;
        // 同一次滞空只提示一次。短时间反复跨过高度线也不会刷新同一提示。
        boolean repeat = hint.equals(visit.lastHint) && (now - visit.lastSeen <= 40 || now - visit.lastShown < 200);
        visit.lastSeen = now;
        if (repeat) return;
        visit.lastHint = hint;
        visit.lastShown = now;
        player.displayClientMessage(Component.translatableWithFallback("pasterdreambugfix.wind." + hint, fallback), true);
        Pasterdreambugfix.LOGGER.debug("Wind Journey entry hint for {}: {}", player.getUUID(), hint);
    }
}
