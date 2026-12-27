package com.hp.pasterdreambugfix;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class PasterdreambugfixTags {
    private static final CompoundTag EMPTY = new CompoundTag();

    private PasterdreambugfixTags() {}

    public static CompoundTag animation(ItemStack stack) {
        var item = stack.getItem();
        if (item instanceof net.pasterdream.item.DreamMeterItem || item instanceof net.pasterdream.item.ShadowHandLanternItem
                || item instanceof net.pasterdream.item.MachineWingItem || item instanceof net.pasterdream.item.AngelWingItem
                || item instanceof net.pasterdream.item.ForsakensWingItem) return read(stack);
        return EMPTY;
    }

    // 仅供已确认不会向缺失标签写入的读取点使用。
    public static CompoundTag read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? EMPTY : tag;
    }
}
