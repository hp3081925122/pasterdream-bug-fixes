package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.world.inventory.DreamAccumulatorGuiMenu;
import net.pasterdream.world.inventory.DreamCauldronGuiMenu;
import net.pasterdream.world.inventory.DyedreamDeskGuiMenu;
import net.pasterdream.world.inventory.MeltdreamChestGui0Menu;
import net.pasterdream.world.inventory.PicnicBasketGuiMenu;
import net.pasterdream.world.inventory.ResearchTableGuiMenu;
import net.pasterdream.world.inventory.ShadowChestGuiMenu;
import net.pasterdream.world.inventory.ShadowDeskGuiMenu;
import net.pasterdream.world.inventory.StorageBag0GuiMenu;
import net.pasterdream.world.inventory.StorageBagGuiMenu;
import net.pasterdream.world.inventory.TheEndlessBookOfDreamSeekersGuiMenu;
import net.pasterdream.world.inventory.WeaponWorkshopGuiMenu;
import net.pasterdream.world.inventory.WindmoorCrateGuiMenu;
import net.pasterdream.world.inventory.WorkshopAnvilGuiMenu;
import net.pasterdream.world.inventory.WorkshopBlastGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
        DreamAccumulatorGuiMenu.class,
        DreamCauldronGuiMenu.class,
        DyedreamDeskGuiMenu.class,
        MeltdreamChestGui0Menu.class,
        PicnicBasketGuiMenu.class,
        ResearchTableGuiMenu.class,
        ShadowChestGuiMenu.class,
        ShadowDeskGuiMenu.class,
        StorageBag0GuiMenu.class,
        StorageBagGuiMenu.class,
        TheEndlessBookOfDreamSeekersGuiMenu.class,
        WeaponWorkshopGuiMenu.class,
        WindmoorCrateGuiMenu.class,
        WorkshopAnvilGuiMenu.class,
        WorkshopBlastGuiMenu.class
})
abstract class QuickMoveMixin {
    @Redirect(method = "moveItemStackTo", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean pd$checkSource(Slot slot, ItemStack existing, ItemStack incoming, int start, int end, boolean reverse) {
        return !existing.isEmpty() && slot.mayPlace(incoming);
    }
}
