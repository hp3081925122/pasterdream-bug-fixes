package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.TemporaryMode;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosArenaPortalsPr0Procedure.class,
        net.pasterdream.procedures.AaroncoshandspawnblockPr0Procedure.class,
        net.pasterdream.procedures.AaroncoshandspawnblockPr1Procedure.class
}, remap = false)
abstract class ArenaModeMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/level/ServerPlayer;setGameMode(Lnet/minecraft/world/level/GameType;)Z"))
    private static boolean pd$mode(ServerPlayer player, GameType mode) {
        return TemporaryMode.apply(player, mode, true);
    }
}
