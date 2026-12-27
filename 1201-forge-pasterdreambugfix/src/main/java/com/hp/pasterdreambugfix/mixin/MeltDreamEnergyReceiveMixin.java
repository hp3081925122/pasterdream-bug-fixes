package com.hp.pasterdreambugfix.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.network.NetworkEvent;
import net.pasterdream.communication.MeltDreamEnergyDataMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Supplier;

@Mixin(value = MeltDreamEnergyDataMessage.class, remap = false)
abstract class MeltDreamEnergyReceiveMixin {
    @Shadow @org.spongepowered.asm.mixin.Final private CompoundTag capabilityNBT;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void pd$available(Supplier<NetworkEvent.Context> supplier, CallbackInfo ci) {
        // 通道已经切到主线程，退出世界后丢弃迟到的数据。
        if (Minecraft.getInstance().player == null || capabilityNBT == null) {
            supplier.get().setPacketHandled(true);
            ci.cancel();
        }
    }
}
