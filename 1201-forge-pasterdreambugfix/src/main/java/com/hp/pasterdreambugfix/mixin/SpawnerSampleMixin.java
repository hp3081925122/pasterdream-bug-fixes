package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import net.pasterdream.procedures.DreamSpawner0Pr2Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamSpawner0Pr2Procedure.class, remap = false)
abstract class SpawnerSampleMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$sample(Level level, int x, int y, int z, Player player, CallbackInfo ci) {
        ci.cancel();
        if (level.isClientSide()) return;
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof SpawnEggItem)) return;
        if (level.getBlockEntity(new BlockPos(x, y, z)) instanceof DreamSpawner0BlockEntity spawner && spawner.isEmpty()) {
            // 原交互不消耗手中刷怪蛋。样本写入方块数据，避免漏斗取走手持栈的副本。
            spawner.getPersistentData().put("pasterdreambugfix_egg", stack.copyWithCount(1).save(new CompoundTag()));
            spawner.setChanged();
        }
    }
}
