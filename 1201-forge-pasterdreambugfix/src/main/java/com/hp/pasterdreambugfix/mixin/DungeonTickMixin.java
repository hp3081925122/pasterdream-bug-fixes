package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.pasterdream.block.ShadowDungeonPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShadowDungeonPortalBlock.class)
abstract class DungeonTickMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void pd$stopIdle(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        var portal = level.getBlockEntity(pos);
        if (portal == null || !portal.getPersistentData().getBoolean("cd")) ci.cancel();
    }
}
