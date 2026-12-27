package com.hp.pasterdreambugfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.TruestMoltengoldWandPr1Procedure.class
}, remap = false)
abstract class WandOwnerMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean pd$owner(ServerLevel level, Entity spawned, LevelAccessor world,
                                    double x, double y, double z, Entity victim, Entity caster) {
        if (spawned instanceof Projectile projectile && projectile.getOwner() == null) projectile.setOwner(caster);
        return level.addFreshEntity(spawned);
    }
}
