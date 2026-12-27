package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.procedures.ShadowDungeonPortalPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShadowDungeonPortalPr0Procedure.class, remap = false)
abstract class DungeonActivationMixin {
    @Inject(method = "execute", at = @At("RETURN"))
    private static void pd$wake(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!(world instanceof ServerLevel level)) return;
        var pos = BlockPos.containing(x, y, z);
        var portal = level.getBlockEntity(pos);
        if (portal != null && portal.getBlockState().is(PasterdreamModBlocks.SHADOW_DUNGEON_PORTAL.get())
                && portal.getPersistentData().getBoolean("cd")) {
            portal.setChanged();
            level.scheduleTick(pos, portal.getBlockState().getBlock(), 20);
        }
    }
}
