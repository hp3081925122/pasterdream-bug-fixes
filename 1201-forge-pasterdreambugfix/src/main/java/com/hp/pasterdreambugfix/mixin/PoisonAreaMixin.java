package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = {
        net.pasterdream.procedures.PoisonSpellPr0Procedure.class
}, remap = false)
abstract class PoisonAreaMixin {
    @ModifyArg(method = "*", index = 0, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static Class<?> pd$targetType(Class<?> type) {
        return type == net.minecraft.world.entity.Entity.class ? LivingEntity.class : type;
    }
}
