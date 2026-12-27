package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.block.entity.ShadowBlastFurnaceTileEntity;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {DreamCauldronTileEntity.class, ShadowBlastFurnaceTileEntity.class, WorkshopBlastBlockEntity.class}, remap = false)
abstract class FluidCapabilityMixin extends BaseContainerBlockEntity {
    @Shadow(remap = false) @Final private FluidTank fluidTank;
    @Unique private LazyOptional<FluidTank> pd$tank;

    protected FluidCapabilityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true)
    private <T> void pd$fluid(Capability<T> cap, Direction side, CallbackInfoReturnable<LazyOptional<T>> cir) {
        if (cap != ForgeCapabilities.FLUID_HANDLER || isRemoved()) return;
        if (pd$tank == null) pd$tank = LazyOptional.of(() -> fluidTank);
        cir.setReturnValue(pd$tank.cast());
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        if (pd$tank != null) {
            pd$tank.invalidate();
            pd$tank = null;
        }
    }
}
