package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.items.ItemHandlerHelper;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.configuration.PasterdreamConfigCommonConfiguration;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.LampShadowPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LampShadowPr0Procedure.class, remap = false)
abstract class ShadowTitleMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$title(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        ci.cancel();
        if (!(entity instanceof ServerPlayer player)) return;
        var dimension = player.level().dimension();
        player.connection.send(new ClientboundSetTitlesAnimationPacket(30, 40, 20));
        PasterdreamMod.queueServerWork(5, () -> {
            if (player.isRemoved()) return;
            if (player.level().dimension() == dimension) {
                player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("pasterdreambugfix.shadow_title")));
            }
            if (PasterdreamConfigCommonConfiguration.IN_LAMP_SHADOW_GIVE_PALE_BONENEEDLE.get()) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(PasterdreamModItems.PALE_BONENEEDLE.get()));
            }
        });
    }
}
