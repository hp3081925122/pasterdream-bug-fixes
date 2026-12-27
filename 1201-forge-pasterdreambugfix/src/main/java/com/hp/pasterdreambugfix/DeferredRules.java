package com.hp.pasterdreambugfix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.GameRules;
import net.pasterdream.init.PasterdreamModGameRules;

public final class DeferredRules {
    private static final List<Runnable> PENDING = new ArrayList<>();

    private DeferredRules() {}

    public static <T extends GameRules.Value<T>> GameRules.Key<T> defer(String id, GameRules.Category category, GameRules.Type<T> type) {
        // 原版以规则名比较键。保留原字段的即时可用性，只推迟共享表的写入。
        PENDING.add(() -> GameRules.register(id, category, type));
        return new GameRules.Key<>(id, category);
    }

    public static void register() {
        // 读取字段，确保七条规则的类初始化已全部完成。
        var first = PasterdreamModGameRules.RANDOMCOORDX;
        PENDING.forEach(Runnable::run);
        Pasterdreambugfix.LOGGER.debug("Registered {} deferred PasterDream rules starting with {}", PENDING.size(), first);
        PENDING.clear();
    }
}
