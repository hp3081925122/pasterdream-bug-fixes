package com.hp.pasterdreambugfix.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.pasterdream.procedures.TwilightLanternPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TwilightLanternPr0Procedure.class, remap = false)
abstract class LanternSpawnMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/commands/Commands;performPrefixedCommand(Lnet/minecraft/commands/CommandSourceStack;Ljava/lang/String;)I"))
    private static int pd$spawn(Commands commands, CommandSourceStack source, String command) {
        if (!(source.getEntity() instanceof ServerPlayer player) || player.isRemoved()
                || player.level().dimension() != Level.OVERWORLD) return 0;
        // 有自定义出生点命令的服务器仍按原约定处理，其余返回主世界出生点。
        if (commands.getDispatcher().getRoot().getChild("spawn") != null) {
            return commands.performPrefixedCommand(source.withSuppressedOutput(), command);
        }
        var pos = source.getLevel().getSharedSpawnPos();
        player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return 1;
    }
}
