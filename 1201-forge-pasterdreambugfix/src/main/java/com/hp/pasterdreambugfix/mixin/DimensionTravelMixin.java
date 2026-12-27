package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosArenaPortalsPr0Procedure.class,
        net.pasterdream.procedures.AaroncoshandspawnblockPr1Procedure.class,
        net.pasterdream.procedures.CloudmistBuffPr0Procedure.class,
        net.pasterdream.procedures.DyedreamCrackPr1Procedure.class,
        net.pasterdream.procedures.FondillusionBuffPr0Procedure.class,
        net.pasterdream.procedures.PaleBoneneedlePr0Procedure.class,
        net.pasterdream.procedures.RootsPaleBoneneedlePr0Procedure.class,
        net.pasterdream.procedures.ShadowNpc0Pr0Procedure.class,
        net.pasterdream.procedures.SleepPr0Procedure.class,
        net.pasterdream.procedures.TwilightLanternPr0Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr0Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr1Procedure.class,
        net.pasterdream.procedures.WorldSpawnPr2Procedure.class
}, remap = false)
abstract class DimensionTravelMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private static void pd$skipRespawnRequest(ServerGamePacketListenerImpl connection, Packet<?> packet) {
        // 普通跨维传送由原版同步。仅过滤会让客户端请求重生的通关事件。
        if (packet instanceof ClientboundGameEventPacket event && event.getEvent() == ClientboundGameEventPacket.WIN_GAME) return;
        connection.send(packet);
    }
}
