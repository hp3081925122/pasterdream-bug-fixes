package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.pasterdream.world.inventory.PicnicBasketGuiMenu;
import net.pasterdream.world.inventory.ShadowChestGuiMenu;
import net.pasterdream.world.inventory.WindmoorCrateGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {PicnicBasketGuiMenu.class, ShadowChestGuiMenu.class, WindmoorCrateGuiMenu.class}, remap = false)
abstract class LootMenuMixin {
    @Shadow(remap = false) private BlockEntity boundBlockEntity;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void pd$openLoot(int id, Inventory inventory, FriendlyByteBuf data, CallbackInfo ci) {
        if (inventory.player instanceof ServerPlayer player && !player.isSpectator()
                && boundBlockEntity instanceof RandomizableContainerBlockEntity box && box.getLevel() == player.level()) {
            box.unpackLootTable(player);
        }
    }
}
