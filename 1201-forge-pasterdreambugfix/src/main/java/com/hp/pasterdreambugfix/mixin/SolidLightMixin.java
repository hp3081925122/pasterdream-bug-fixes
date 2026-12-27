package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.pasterdream.block.ShadowBlastFurnaceBlock.class, net.pasterdream.block.ThickCloudBlock.class})
abstract class SolidLightMixin {
    @Inject(method = "getLightBlock", at = @At("HEAD"), cancellable = true)
    private void pd$opaque(BlockState state, BlockGetter world, BlockPos pos, CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(world.getMaxLightLevel());
    }

    @Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
    private void pd$sky(BlockState state, BlockGetter world, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(false);
    }
}
