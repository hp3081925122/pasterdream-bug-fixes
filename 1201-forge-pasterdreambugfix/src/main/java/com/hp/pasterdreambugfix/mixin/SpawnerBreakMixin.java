package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.pasterdream.block.DreamSpawner0Block;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import net.pasterdream.init.PasterdreamModBlocks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DreamSpawner0Block.class)
abstract class SpawnerBreakMixin extends Block {
    private SpawnerBreakMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        // 耗尽后的阶段转换仍按原过程处理，普通拆除只回收真实槽位。
        if (!level.isClientSide() && !next.is(state.getBlock()) && !next.is(PasterdreamModBlocks.DREAM_SPAWNER_1.get())
                && level.getBlockEntity(pos) instanceof DreamSpawner0BlockEntity spawner) {
            Containers.dropContents(level, pos, spawner);
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
