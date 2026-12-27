package com.hp.pasterdreambugfix;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.init.PasterdreamModMobEffects;

public final class TemporaryMode {
    private static final String PREVIOUS = "pasterdreambugfix:guard_mode";
    private static final String ARENA = "pasterdreambugfix:arena";

    private static boolean inArena(ServerPlayer player) {
        return player.level().dimension().location().toString().equals("pasterdream:aaroncos_arena_world");
    }

    public static boolean apply(ServerPlayer player, GameType mode, boolean arena) {
        var data = player.getPersistentData();
        if (mode == GameType.ADVENTURE) {
            if (arena && !inArena(player)) return false;
            GameType before = player.gameMode.getGameModeForPlayer();
            if (before == GameType.SPECTATOR) return false;
            if (arena) data.putBoolean(ARENA, true);
            if (data.contains(PREVIOUS) || before == GameType.ADVENTURE || !player.setGameMode(mode)) return false;
            if (player.gameMode.getGameModeForPlayer() != mode) return false;
            data.putInt(PREVIOUS, before.getId());
            Pasterdreambugfix.LOGGER.debug("Stored temporary adventure mode for {} from {}", player.getUUID(), before);
            return true;
        }
        if (!data.contains(PREVIOUS) && !data.contains(ARENA)) return false;
        // 守护效果刷新会先移除再施加，延后一刻读最终状态。
        if (arena) restore(player);
        else PasterdreamMod.queueServerWork(1, () -> restore(player));
        return true;
    }

    private static void restore(ServerPlayer player) {
        if (player.isRemoved()) return;
        var data = player.getPersistentData();
        if (data.contains(ARENA)) {
            if (inArena(player)) return;
            data.remove(ARENA);
        }
        if (!data.contains(PREVIOUS) || player.hasEffect(PasterdreamModMobEffects.GUARD_BLOCK_BUFF.get())) return;
        GameType previous = GameType.byId(data.getInt(PREVIOUS));
        data.remove(PREVIOUS);
        if (player.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) player.setGameMode(previous);
    }

    public static void clonePlayer(PlayerEvent.Clone event) {
        var old = event.getOriginal().getPersistentData();
        var data = event.getEntity().getPersistentData();
        if (old.contains(PREVIOUS)) data.putInt(PREVIOUS, old.getInt(PREVIOUS));
        if (old.contains(ARENA)) data.putBoolean(ARENA, true);
    }

    public static void reconcile(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) restore(player);
    }
}
