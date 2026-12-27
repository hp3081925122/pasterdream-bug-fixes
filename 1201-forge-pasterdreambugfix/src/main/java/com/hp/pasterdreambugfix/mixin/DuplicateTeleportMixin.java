package com.hp.pasterdreambugfix.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosArenaPortalsPr0Procedure.class,
        net.pasterdream.procedures.AaroncosArenaWorldPr0Procedure.class,
        net.pasterdream.procedures.AaroncoshandspawnblockPr1Procedure.class,
        net.pasterdream.procedures.CloudmistBuffPr0Procedure.class,
        net.pasterdream.procedures.DyedreamCrackPr1Procedure.class,
        net.pasterdream.procedures.ForcedTowerPr1Procedure.class,
        net.pasterdream.procedures.PaleBoneneedlePr0Procedure.class,
        net.pasterdream.procedures.ShadowDungeonPortalPr0Procedure.class,
        net.pasterdream.procedures.ShadowNpc0Pr0Procedure.class,
        net.pasterdream.procedures.SleepPr0Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr0Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr1Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr2Procedure.class
}, remap = false)
abstract class DuplicateTeleportMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;teleport(DDDFF)V"))
    private static void pd$checkPosition(ServerGamePacketListenerImpl connection, double x, double y, double z,
            float yaw, float pitch) {
        // 前面的实体传送已经同步服务端玩家，保留坐标或朝向实际发生变化的二次定位。
        var player = connection.player;
        if (player.getX() == x && player.getY() == y && player.getZ() == z
                && player.getYRot() == yaw && player.getXRot() == pitch) return;
        connection.teleport(x, y, z, yaw, pitch);
    }
}
