package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterdreambugfixTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.pasterdream.procedures.AttributesMindhandPr0Procedure;
import net.pasterdream.procedures.DeepTreasureIfProcedure;
import net.pasterdream.procedures.DeepTreasurePr0Procedure;
import net.pasterdream.procedures.Dreamnotes8Pr1Procedure;
import net.pasterdream.procedures.GrassSwordPr1Procedure;
import net.pasterdream.procedures.ItemTooltipsKilledProcedure;
import net.pasterdream.procedures.RootsPaleBoneneedlePr0Procedure;
import net.pasterdream.procedures.TurnbackCloakPr1Procedure;
import net.pasterdream.procedures.WorkshopAnvilPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        AttributesMindhandPr0Procedure.class,
        DeepTreasureIfProcedure.class,
        DeepTreasurePr0Procedure.class,
        Dreamnotes8Pr1Procedure.class,
        GrassSwordPr1Procedure.class,
        ItemTooltipsKilledProcedure.class,
        RootsPaleBoneneedlePr0Procedure.class,
        TurnbackCloakPr1Procedure.class,
        WorkshopAnvilPr0Procedure.class
}, remap = false)
abstract class ReadTagMixin {
    @Redirect(method = "execute*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getOrCreateTag()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag pd$readOnly(ItemStack stack) {
        return PasterdreambugfixTags.read(stack);
    }
}
