package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.items.IItemHandler;
import net.pasterdream.world.inventory.StorageBag0GuiMenu;
import net.pasterdream.world.inventory.StorageBagGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({StorageBagGuiMenu.class, StorageBag0GuiMenu.class})
abstract class StorageBagMenuMixin extends AbstractContainerMenu {
    @Shadow(remap = false) private IItemHandler internal;

    protected StorageBagMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Unique
    private boolean pd$isOpenBag(ItemStack stack) {
        return !stack.isEmpty() && stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null) == internal;
    }

    @Inject(method = "onPlayerTick", at = @At("HEAD"), remap = false, cancellable = true)
    private static void pd$useBoundHand(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        // 原菜单的 stillValid 已绑定开窗时的手和物品实例，由服务端原生容器生命周期检查。
        ci.cancel();
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (!stillValid(player)) return;
        if (index >= 0 && index < slots.size() && pd$isOpenBag(getSlot(index).getItem())) return;
        if (type == ClickType.SWAP && (button == 40 || button == player.getInventory().selected)
                && pd$isOpenBag(button == 40 ? player.getOffhandItem() : player.getMainHandItem())) return;
        super.clicked(index, button, type, player);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void pd$checkMove(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!stillValid(player) || index < 0 || index >= slots.size() || pd$isOpenBag(getSlot(index).getItem())) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
