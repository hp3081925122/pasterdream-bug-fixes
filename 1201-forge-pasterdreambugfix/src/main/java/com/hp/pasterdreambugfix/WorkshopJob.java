package com.hp.pasterdreambugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import net.pasterdream.procedures.WorkshopBlastPr0Procedure;

public interface WorkshopJob {
    String FIELD = "Lnet/pasterdream/network/PasterdreamModVariables;weapon_workshop_item:Lnet/minecraft/world/item/ItemStack;";
    String KEY = "pasterdreambugfix_workpiece";

    ItemStack pd$workpiece();
    void pd$workpiece(ItemStack stack);

    static boolean advance(LevelAccessor world, BlockPos pos) {
        if (!(world instanceof ServerLevel level) || !(world.getBlockEntity(pos) instanceof WorkshopJob job)) return false;
        BlockEntity machine = (BlockEntity) job;
        var data = machine.getPersistentData();
        boolean active = data.getBoolean("switch");
        boolean furnace = machine instanceof WorkshopBlastBlockEntity;
        if (active && job.pd$workpiece().isEmpty()) {
            // 旧版只保存开关。不能从其他设备或当前输入栏推断已经扣掉的原胚。
            data.putBoolean("switch", false);
            data.putDouble("number", 0);
            if (!furnace) {
                data.putDouble("game", 0);
                data.putDouble("score", 0);
            }
            machine.setChanged();
            var state = machine.getBlockState();
            level.sendBlockUpdated(pos, state, state, 3);
            Pasterdreambugfix.LOGGER.warn("Reset workshop with no saved workpiece at {} in {}", pos, level.dimension().location());
            return false;
        }
        Container slots = (Container) machine;
        if (furnace && slots.getItem(2).is(Items.LAVA_BUCKET)) {
            WorkshopBlastPr0Procedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
        }
        if (!slots.getItem(furnace ? 4 : 1).isEmpty()) return false;
        if (active) return true;
        return furnace && !slots.getItem(0).isEmpty();
    }

    static void afterStep(BlockEntity machine) {
        var job = (WorkshopJob) machine;
        if (!machine.getPersistentData().getBoolean("switch")) {
            if (job.pd$workpiece().isEmpty()) return;
            job.pd$workpiece(ItemStack.EMPTY);
            Pasterdreambugfix.LOGGER.debug("Completed workshop job at {}", machine.getBlockPos());
        }
        machine.setChanged();
    }
}
