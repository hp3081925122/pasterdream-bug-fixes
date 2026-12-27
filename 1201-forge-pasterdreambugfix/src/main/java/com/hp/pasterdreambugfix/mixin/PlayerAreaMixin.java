package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosHandBloodlockProcedure.class,
        net.pasterdream.procedures.AaroncosLefthandTickBossbarProcedure.class,
        net.pasterdream.procedures.GuardBlockPr0Procedure.class,
        net.pasterdream.procedures.GuardCrystalPr0Procedure.class,
        net.pasterdream.procedures.QymDoll0Pr1Procedure.class,
        net.pasterdream.procedures.RestrainmoveBlockPr0Procedure.class,
        net.pasterdream.procedures.ShadowBrazierPr1Procedure.class,
        net.pasterdream.procedures.ShadowDungeonPortalPr0Procedure.class,
        net.pasterdream.procedures.SnowVowHeadPr0Procedure.class
}, remap = false)
abstract class PlayerAreaMixin {
    @ModifyArg(method = "*", index = 0, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static Class<?> pd$targetType(Class<?> type) {
        return type == net.minecraft.world.entity.Entity.class ? Player.class : type;
    }
}
