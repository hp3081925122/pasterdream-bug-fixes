package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.WorkshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.pasterdream.block.WorkshopAnvilBlock;
import net.pasterdream.block.WorkshopBlastBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorkshopBlastBlock.class, WorkshopAnvilBlock.class})
abstract class WorkshopRemoveMixin {
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void pd$refund(BlockState old, Level level, BlockPos pos, BlockState next, boolean moving, CallbackInfo ci) {
        if (level.isClientSide() || next.is(old.getBlock()) || !(level.getBlockEntity(pos) instanceof WorkshopJob job)) return;
        ItemStack pending = job.pd$workpiece();
        if (pending.isEmpty()) return;
        job.pd$workpiece(ItemStack.EMPTY);
        Block.popResource(level, pos, pending);
    }
}
