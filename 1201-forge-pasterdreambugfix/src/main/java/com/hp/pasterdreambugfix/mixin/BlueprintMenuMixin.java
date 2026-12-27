package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.BlueprintPages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.pasterdream.world.inventory.BlueprintGui0Menu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlueprintGui0Menu.class, remap = false)
abstract class BlueprintMenuMixin implements BlueprintPages {
    @Unique private int pd$pages;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void pd$readPages(int id, Inventory inventory, FriendlyByteBuf data, CallbackInfo ci) {
        var blueprint = ((BlueprintGui0Menu) (Object) this).getBluePrint();
        pd$pages = data != null && data.readableBytes() >= 4 ? data.readInt()
                : blueprint == null ? 0 : blueprint.getMaxPage();
    }

    @Override
    public int pd$pageCount() {
        return Math.max(1, pd$pages);
    }

    @Inject(method = "refreshSlot", at = @At("HEAD"), cancellable = true)
    private void pd$validate(Player player, int index, CallbackInfo ci) {
        var blueprint = ((BlueprintGui0Menu) (Object) this).getBluePrint();
        if (player.level().isClientSide || blueprint == null || index < 0 || index >= blueprint.getMaxPage()) {
            ci.cancel();
        }
    }

    @Redirect(method = "refreshSlot", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;broadcastChanges()V"))
    private void pd$deferBroadcast(AbstractContainerMenu menu) {
        // 整页更新完成后统一同步。
    }

    @Inject(method = "refreshSlot", at = @At("RETURN"))
    private void pd$syncPage(Player player, int index, CallbackInfo ci) {
        if (player.containerMenu == (Object) this) player.containerMenu.broadcastChanges();
    }
}
