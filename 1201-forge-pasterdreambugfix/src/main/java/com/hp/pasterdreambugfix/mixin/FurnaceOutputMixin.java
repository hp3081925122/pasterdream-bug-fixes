package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.pasterdream.block.ShadowBlastFurnaceBlock;
import net.pasterdream.block.entity.ShadowBlastFurnaceTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ShadowBlastFurnaceTileEntity.class, remap = false)
abstract class FurnaceOutputMixin {
    @Inject(method = "blastingTick", at = @At("HEAD"), cancellable = true)
    private static void pd$idle(Level level, BlockPos pos, BlockState state, ShadowBlastFurnaceTileEntity furnace, CallbackInfo ci) {
        if (furnace.getWorkRecipeID() == null && furnace.getBlastingTime() == 0
                && furnace.getItem(0).isEmpty() && furnace.getItem(4).isEmpty()
                && !state.getValue(ShadowBlastFurnaceBlock.WORKING)) ci.cancel();
    }

    @Redirect(method = "blastingTick", require = 2, allow = 2, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;isSameItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean pd$compatible(ItemStack produced, ItemStack existing) {
        return ItemStack.isSameItemSameTags(produced, existing);
    }
}
