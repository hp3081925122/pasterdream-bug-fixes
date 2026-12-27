package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.pasterdream.PasterdreamMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Mixin(value = PasterdreamMod.class, remap = false)
abstract class ServerWorkMixin {
    @Shadow private static int messageID;

    @Inject(method = "addNetworkMessage", at = @At("HEAD"), cancellable = true)
    private static <T> void pd$register(Class<T> type, BiConsumer<T, FriendlyByteBuf> encode,
            Function<FriendlyByteBuf, T> decode, BiConsumer<T, Supplier<NetworkEvent.Context>> handle, CallbackInfo ci) {
        synchronized (PasterdreamMod.class) {
            PasterdreamMod.PACKET_HANDLER.registerMessage(messageID, type, encode, decode, handle);
            messageID++;
        }
        ci.cancel();
    }

    @Inject(method = "queueServerWork", at = @At("HEAD"), cancellable = true)
    private static void pd$offer(int delay, Runnable task, CallbackInfo ci) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread() && task != null) {
            Pasterdreambugfix.WORK.schedule(delay, task);
        }
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void pd$advance(TickEvent.ServerTickEvent event, CallbackInfo ci) {
        if (event.phase == TickEvent.Phase.END) Pasterdreambugfix.WORK.advance();
        ci.cancel();
    }
}
