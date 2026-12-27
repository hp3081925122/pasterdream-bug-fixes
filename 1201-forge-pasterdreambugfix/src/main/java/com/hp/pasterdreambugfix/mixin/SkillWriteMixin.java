package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.SkillState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosLefthandSkillProcedure.class,
        net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure.class,
        net.pasterdream.procedures.AaroncosRighthandSkillProcedure.class,
        net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure.class,
        net.pasterdream.procedures.BlackBeetleMotherPr0Procedure.class,
        net.pasterdream.procedures.CrazyTerrorbeakPr2Procedure.class,
        net.pasterdream.procedures.ShadowSquealGhost0Pr0Procedure.class,
        net.pasterdream.procedures.TerrorbeakPr2Procedure.class
}, remap = false)
abstract class SkillWriteMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;getScoreboard()Lnet/minecraft/world/scores/Scoreboard;"))
    private static Scoreboard pd$localBoard(Level level, LevelAccessor world, double x, double y, double z, Entity entity) {
        return ((SkillState) entity).pd$skills();
    }
}
