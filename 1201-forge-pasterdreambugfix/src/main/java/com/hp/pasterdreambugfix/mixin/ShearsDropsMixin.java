package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.pasterdream.event.BlocksEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Block.class)
abstract class ShearsDropsMixin {
    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;"
            + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;"
            + "Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void pd$harvest(BlockState state, ServerLevel level, BlockPos pos, BlockEntity blockEntity,
            Entity source, ItemStack tool, CallbackInfoReturnable<List<ItemStack>> result) {
        if (!(source instanceof Player player) || player.isCreative()) return;
        boolean pliers = tool.is(net.pasterdream.init.PasterdreamModItems.PLIERS.get())
                && state.is(com.hp.pasterdreambugfix.AreaHarvest.PLANTS);
        if (!pliers && !(state.is(BlocksEvent.BLOCK_CAN_SHEARS) && tool.canPerformAction(ToolActions.SHEARS_DIG))) return;
        var plant = new ItemStack(state.getBlock());
        if (plant.isEmpty()) return;
        var drops = result.getReturnValue();
        for (var drop : drops) {
            if (!drop.isEmpty() && drop.is(plant.getItem())) return;
        }
        // 有些草的原始掉落是不可修改的单元素空气列表。
        var updated = new ArrayList<ItemStack>(drops.size() + 1);
        for (var drop : drops) if (!drop.isEmpty()) updated.add(drop);
        updated.add(plant);
        result.setReturnValue(updated);
    }
}
