package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.init.PasterdreamModFluids;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.DreamCauldronPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamCauldronPr0Procedure.class, remap = false)
abstract class CauldronFillMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$checkFill(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!(world instanceof ServerLevel level)
                || !(level.getBlockEntity(BlockPos.containing(x, y, z)) instanceof DreamCauldronTileEntity pot)) {
            ci.cancel();
            return;
        }
        var input = pot.getItem(4);
        if (input.getCount() != 1 || !input.is(PasterdreamModItems.MELTDREAM_LIQUID_BUCKET.get())) {
            ci.cancel();
            return;
        }
        var output = pot.getItem(5);
        if (!output.isEmpty() && (!ItemStack.isSameItemSameTags(output, new ItemStack(Items.BUCKET))
                || output.getCount() >= Math.min(output.getMaxStackSize(), pot.getMaxStackSize()))) {
            Pasterdreambugfix.LOGGER.debug("Blocked cauldron refill at {} due to return slot", pot.getBlockPos());
            ci.cancel();
            return;
        }
        // 整桶可接收时才进入原版补液、退桶和声音流程。
        var tank = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        if (tank == null || tank.fill(new FluidStack(PasterdreamModFluids.MELTDREAM_LIQUID.get(), 1000),
                IFluidHandler.FluidAction.SIMULATE) != 1000) ci.cancel();
    }
}
