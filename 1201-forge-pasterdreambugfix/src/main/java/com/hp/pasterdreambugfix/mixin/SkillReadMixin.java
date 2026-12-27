package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.SkillState;
import net.minecraft.world.entity.Entity;
import net.pasterdream.entity.AaroncosLefthand0Entity;
import net.pasterdream.entity.AaroncosRighthand0Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$1",
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$2",
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$3",
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$4",
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$5",
        "net.pasterdream.procedures.AaroncosLefthandSkillProcedure$6",
        "net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure$1",
        "net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure$2",
        "net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure$3",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$1",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$2",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$3",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$4",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$5",
        "net.pasterdream.procedures.AaroncosRighthandSkillProcedure$6",
        "net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure$1",
        "net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure$2",
        "net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure$3",
        "net.pasterdream.procedures.BlackBeetleMotherPr0Procedure$1",
        "net.pasterdream.procedures.CrazyTerrorbeakPr2Procedure$1",
        "net.pasterdream.procedures.ShadowSquealGhost0Pr0Procedure$1",
        "net.pasterdream.procedures.TerrorbeakPr2Procedure$1"
}, remap = false)
abstract class SkillReadMixin {
    @Inject(method = "getScore", at = @At("HEAD"), cancellable = true)
    private void pd$read(String key, Entity entity, CallbackInfoReturnable<Integer> result) {
        // 双手的入场开关来自延迟任务。区块重载后用实体存活时间兜底，避免技能永久锁死。
        if ("switch".equals(key) && entity.tickCount >= 100
                && (entity instanceof AaroncosLefthand0Entity || entity instanceof AaroncosRighthand0Entity)) {
            result.setReturnValue(1);
            return;
        }
        var board = ((SkillState) entity).pd$skills();
        var objective = board.getObjective(key);
        result.setReturnValue(objective == null ? 0 :
                board.getOrCreatePlayerScore(entity.getScoreboardName(), objective).getScore());
    }
}
