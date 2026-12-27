package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.pasterdream.block.ChargedAmethystBlockBlock.class, net.pasterdream.block.PinkslimeBlockBlock.class})
abstract class TranslucentLightMixin extends Block {
    protected TranslucentLightMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "getLightBlock", at = @At("HEAD"), cancellable = true)
    private void pd$glass(CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(0);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
        return true;
    }
}
