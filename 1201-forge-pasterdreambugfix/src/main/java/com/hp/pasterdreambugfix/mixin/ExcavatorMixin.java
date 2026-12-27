package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.AreaHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.level.block.Blocks;
import net.pasterdream.item.ExcavatorItem;

@Mixin(ExcavatorItem.class)
abstract class ExcavatorMixin {
    @SuppressWarnings("deprecation")
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void pd$excavate(UseOnContext context, CallbackInfoReturnable<InteractionResult> result) {
        BlockPos origin = context.getClickedPos();
        var first = context.getLevel().getBlockState(origin);
        if (context.getPlayer() == null || !(first.is(Blocks.STONE) || first.is(Blocks.DEEPSLATE))) {
            result.setReturnValue(InteractionResult.FAIL);
            return;
        }
        result.setReturnValue(InteractionResult.SUCCESS);
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) return;
        var direction = player.getMotionDirection();
        int dx = direction.getStepX();
        int dz = direction.getStepZ();
        var tool = context.getItemInHand();
        int count = 0;
        for (int y = 0; y < 5; y++) {
            for (int side = -2; side <= 2; side++) {
                for (int depth = 0; depth < 20; depth++) {
                    BlockPos pos = origin.offset(depth * dx - side * dz, y, depth * dz + side * dx);
                    if (!level.hasChunkAt(pos.getX(), pos.getZ())) continue;
                    var state = level.getBlockState(pos);
                    if ((state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE))
                            && AreaHarvest.harvest(level, player, tool, pos, state, context.getClickedFace(), false)) count++;
                }
            }
        }
        if (count == 0) result.setReturnValue(InteractionResult.FAIL);
        else if (!player.isCreative()) tool.shrink(1);
        com.hp.pasterdreambugfix.Pasterdreambugfix.LOGGER.debug("Excavator removed {} blocks", count);
    }
}
