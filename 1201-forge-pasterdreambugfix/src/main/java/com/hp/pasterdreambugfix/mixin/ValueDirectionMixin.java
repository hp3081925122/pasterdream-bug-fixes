package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.pasterdream.communication.MeltDreamEnergyDataMessage;
import net.pasterdream.communication.SanDataMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(value = {MeltDreamEnergyDataMessage.class, SanDataMessage.class}, remap = false)
abstract class ValueDirectionMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void pd$clientOnly(Supplier<NetworkEvent.Context> supplier, CallbackInfo ci) {
        var context = supplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            ci.cancel();
        }
    }
}
