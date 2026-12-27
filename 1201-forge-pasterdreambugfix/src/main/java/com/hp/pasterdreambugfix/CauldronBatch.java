package com.hp.pasterdreambugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.pasterdream.block.entity.DreamCauldronTileEntity;

public final class CauldronBatch {
    public interface Holder {
        CauldronBatch pd$batch();
        void pd$batch(CauldronBatch value);
    }

    private final DreamCauldronTileEntity pot;
    private final ItemStack[] ingredients = new ItemStack[4];
    public Runnable drain;
    public Runnable consume;
    public Runnable output;

    public CauldronBatch(DreamCauldronTileEntity pot) {
        this.pot = pot;
        for (int i = 0; i < ingredients.length; i++) ingredients[i] = pot.getItem(i).copyWithCount(1);
    }

    public static Holder holder(LevelAccessor world, double x, double y, double z) {
        var block = world.getBlockEntity(BlockPos.containing(x, y, z));
        return block instanceof DreamCauldronTileEntity ? (Holder) block : null;
    }

    // 绑定启动时的方块实体。先校验全部输入，再在出锅的同一刻调用原配方的四个步骤。
    public void finish(Runnable eject) {
        try {
            if (pot.isRemoved() || pot.getLevel() == null || pot.getLevel().getBlockEntity(pot.getBlockPos()) != pot
                    || drain == null || consume == null || output == null || !pot.getItem(6).isEmpty()) return;
            for (int i = 0; i < ingredients.length; i++) {
                if (!ItemStack.isSameItemSameTags(ingredients[i], pot.getItem(i))) return;
            }
            var fluid = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
            if (fluid == null || fluid.drain(100, IFluidHandler.FluidAction.SIMULATE).getAmount() != 100) return;
            drain.run();
            consume.run();
            output.run();
            eject.run();
            pot.setChanged();
        } finally {
            ((Holder) pot).pd$batch(null);
        }
    }
}
