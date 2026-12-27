package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import net.pasterdream.procedures.DreamSpawner0Pr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DreamSpawner0Pr0Procedure.class, remap = false)
abstract class SpawnerTickMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/pasterdream/block/entity/DreamSpawner0BlockEntity;getItem(I)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack pd$egg(DreamSpawner0BlockEntity spawner, int slot) {
        var stack = spawner.getItem(slot);
        // 旧存档和管道实际投入的物品优先。异常物品仍允许取回，跳过原过程的强制类型转换。
        if (stack.isEmpty() && spawner.getPersistentData().contains("pasterdreambugfix_egg")) {
            stack = ItemStack.of(spawner.getPersistentData().getCompound("pasterdreambugfix_egg"));
        }
        return stack.getItem() instanceof SpawnEggItem ? stack : ItemStack.EMPTY;
    }
}
