package com.hp.pasterdreambugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

public final class AreaHarvest {
    public static final TagKey<Block> PLANTS = BlockTags.create(ResourceLocation.fromNamespaceAndPath("pasterdream", "plier_plants"));

    public static boolean harvest(ServerLevel level, ServerPlayer player, ItemStack tool, BlockPos pos,
                                  BlockState state, Direction face, boolean pliers) {
        if (tool.isEmpty() || !level.mayInteract(player, pos)
                || player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer())
                || state.getDestroySpeed(level, pos) < 0) return false;
        var event = new BlockEvent.BreakEvent(level, pos, state, player);
        if (MinecraftForge.EVENT_BUS.post(event) || level.getBlockState(pos) != state) return false;
        // 只在实际移除成功后结算。直接调用玩家挖掘入口会递归触发锤子的范围挖掘。
        var blockEntity = level.getBlockEntity(pos);
        if (!state.onDestroyedByPlayer(level, pos, player, true, level.getFluidState(pos))) return false;
        Block block = state.getBlock();
        block.destroy(level, pos, state);
        if (pliers) {
            Block.popResource(level, pos, new ItemStack(block));
        } else {
            state.spawnAfterBreak(level, pos, tool, true);
            for (var drop : Block.getDrops(state, level, pos, blockEntity, player, tool)) {
                Block.popResourceFromFace(level, pos, face, drop);
            }
            if (event.getExpToDrop() > 0) block.popExperience(level, pos, event.getExpToDrop());
        }
        return true;
    }
}
