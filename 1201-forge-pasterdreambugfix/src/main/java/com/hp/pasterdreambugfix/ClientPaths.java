package com.hp.pasterdreambugfix;

import net.minecraft.resources.ResourceLocation;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientPaths {
    private static final ConcurrentHashMap<String, ResourceLocation> PATHS = new ConcurrentHashMap<>();

    public static ResourceLocation model(String namespace, String path) {
        if (!namespace.equals("pasterdream")) return ResourceLocation.fromNamespaceAndPath(namespace, path);
        var cached = PATHS.get(path);
        if (cached != null) return cached;
        // 模型贴图可带动态后缀，只保留有限数量的路径，不缓存贴图对象。
        if (PATHS.size() >= 1024) return ResourceLocation.fromNamespaceAndPath(namespace, path);
        return PATHS.computeIfAbsent(path, key -> ResourceLocation.fromNamespaceAndPath("pasterdream", key));
    }

    public static ResourceLocation screen(String id) {
        return PATHS.computeIfAbsent(id, ResourceLocation::parse);
    }
}
