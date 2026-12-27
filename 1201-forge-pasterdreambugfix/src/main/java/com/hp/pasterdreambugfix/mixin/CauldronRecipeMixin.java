package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.CauldronBatch;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullConsumer;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.procedures.DreamCauldronPr1Procedure;
import net.pasterdream.procedures.DreamCauldronRecipePr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DreamCauldronRecipePr0Procedure.class, remap = false)
abstract class CauldronRecipeMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$check(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (world.isClientSide()) {
            ci.cancel();
            return;
        }
        var holder = CauldronBatch.holder(world, x, y, z);
        if (holder == null || holder.pd$batch() != null || !((DreamCauldronTileEntity) holder).getItem(6).isEmpty()) ci.cancel();
    }

    @Redirect(method = "execute", require = 5, at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/procedures/DreamCauldronPr1Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private static void pd$begin(LevelAccessor world, double x, double y, double z, Entity entity) {
        var holder = CauldronBatch.holder(world, x, y, z);
        holder.pd$batch(new CauldronBatch((DreamCauldronTileEntity) holder));
        DreamCauldronPr1Procedure.execute(world, x, y, z, entity);
    }

    @Redirect(method = "execute", require = 5, allow = 5, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/util/LazyOptional;ifPresent(Lnet/minecraftforge/common/util/NonNullConsumer;)V"))
    private static void pd$fluid(LazyOptional<IFluidHandler> tank, NonNullConsumer<IFluidHandler> debit,
                                 LevelAccessor world, double x, double y, double z, Entity entity) {
        CauldronBatch.holder(world, x, y, z).pd$batch().drain = () -> tank.ifPresent(debit);
    }

    @Redirect(method = "execute", require = 10, allow = 10, at = @At(value = "INVOKE",
            target = "Lnet/pasterdream/PasterdreamMod;queueServerWork(ILjava/lang/Runnable;)V"))
    private static void pd$collect(int delay, Runnable action, LevelAccessor world, double x, double y, double z, Entity entity) {
        var batch = CauldronBatch.holder(world, x, y, z).pd$batch();
        if (delay == 58) batch.consume = action;
        else if (delay == 59) batch.output = action;
    }
}
