package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.server.ServerLifecycleHooks;
import net.pasterdream.capability.SanCapability;
import net.pasterdream.init.PasterdreamModGameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = SanCapability.class, remap = false)
abstract class ServerSanCheckMixin {
    /**
     * @author hp
     * @reason 原方法在同一局部变量中合并客户端和服务端类型，专用服重算栈帧会解析客户端类。
     */
    @Overwrite
    public static boolean IsSanCheckSystem() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.getGameRules().getBoolean(PasterdreamModGameRules.SANCHECKSYSTEM);
    }
}
