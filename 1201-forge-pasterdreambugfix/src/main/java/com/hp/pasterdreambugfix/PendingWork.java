package com.hp.pasterdreambugfix;

import java.util.ArrayList;
import java.util.TreeMap;

// 服务端主线程按到期刻分组。同刻依入队顺序执行，回调中新排的任务最早下一刻运行。
public final class PendingWork {
    private final TreeMap<Long, ArrayList<Runnable>> byTick = new TreeMap<>();
    private long tick;

    public void schedule(int delay, Runnable action) {
        byTick.computeIfAbsent(tick + Math.max(1, delay), ignored -> new ArrayList<>()).add(action);
    }

    public void advance() {
        tick++;
        if (byTick.isEmpty() || byTick.firstKey() > tick) return;
        var ready = byTick.pollFirstEntry().getValue();
        for (Runnable task : ready) {
            try {
                task.run();
            } catch (RuntimeException exception) {
                Pasterdreambugfix.LOGGER.error("PasterDream delayed task failed at tick {}", tick, exception);
            }
        }
    }

    public void clear() {
        byTick.clear();
        tick = 0;
    }
}
