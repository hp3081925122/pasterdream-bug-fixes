package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.pasterdream.capability.MeltDreamEnergyCapability;
import net.pasterdream.capability.SanCapability;
import net.pasterdream.command.AttributesCommandCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AttributesCommandCommand.class, remap = false)
abstract class AttributeMessageMixin {

    @Inject(method = {"lambda$registerCommand$1", "lambda$registerCommand$4", "lambda$registerCommand$7"}, at = @At("HEAD"), cancellable = true)
    private static void pd$san(ServerPlayer player, SanCapability san, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(Component.translatable("pasterdreambugfix.command.san", player.getName(), san.getSanValue()));
    }

    @Inject(method = {"lambda$registerCommand$20", "lambda$registerCommand$23", "lambda$registerCommand$26"}, at = @At("HEAD"), cancellable = true)
    private static void pd$energy(ServerPlayer player, MeltDreamEnergyCapability energy, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(Component.translatable("pasterdreambugfix.command.energy", player.getName(), energy.getMeltDreamEnergy()));
    }

    @Inject(method = {"lambda$registerCommand$10", "lambda$registerCommand$15"}, at = @At("HEAD"), cancellable = true)
    private static void pd$normal(ServerPlayer player, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(Component.translatable("pasterdreambugfix.command.normal", player.getName()));
    }

    @Inject(method = {"lambda$registerCommand$12", "lambda$registerCommand$17"}, at = @At("HEAD"), cancellable = true)
    private static void pd$free(ServerPlayer player, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(Component.translatable("pasterdreambugfix.command.free", player.getName()));
    }

    @Inject(method = {"lambda$registerCommand$11", "lambda$registerCommand$16"}, at = @At("HEAD"), cancellable = true)
    private static void pd$override(ServerPlayer player, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(Component.translatable("pasterdreambugfix.command.override", player.getName()));
    }
}
