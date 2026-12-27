package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.SkillState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure.class,
        net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure.class
}, remap = false)
abstract class HandResetMixin {
    @Redirect(method = {"lambda$execute$0", "lambda$execute$1"}, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;getScoreboard()Lnet/minecraft/world/scores/Scoreboard;"))
    private static Scoreboard pd$localBoard(Level level, Entity entity) {
        return ((SkillState) entity).pd$skills();
    }
}
