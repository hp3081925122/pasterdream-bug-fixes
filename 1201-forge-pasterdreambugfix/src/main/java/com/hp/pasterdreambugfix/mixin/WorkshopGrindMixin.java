package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterText;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.WorkshopGrindPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorkshopGrindPr0Procedure.class, remap = false)
abstract class WorkshopGrindMixin {
    // 前九次每次扣一级。最后一次仍须在掷骰和替换主手之前付清。
    @Inject(method = "execute", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.PUTSTATIC,
            target = com.hp.pasterdreambugfix.WorkshopJob.FIELD), cancellable = true)
    private static void pd$lastLevel(LevelAccessor world, double x, double y, double z, Entity user, CallbackInfo ci) {
        if (!(user instanceof Player player) || player.experienceLevel < 1) {
            if (user instanceof Player userPlayer) userPlayer.displayClientMessage(PasterText.message("经验值不足"), true);
            ci.cancel();
            return;
        }
        player.giveExperienceLevels(-1);
    }
}
