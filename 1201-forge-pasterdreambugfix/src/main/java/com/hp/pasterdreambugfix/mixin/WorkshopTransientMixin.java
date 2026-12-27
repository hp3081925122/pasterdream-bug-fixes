package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.pasterdream.network.PasterdreamModVariables;
import net.pasterdream.procedures.WeaponWorkshopInlay0Procedure;
import net.pasterdream.procedures.WorkshopBlastInlay0Procedure;
import net.pasterdream.procedures.WorkshopCauldeonPr0Procedure;
import net.pasterdream.procedures.WorkshopGrindPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {WeaponWorkshopInlay0Procedure.class, WorkshopBlastInlay0Procedure.class,
        WorkshopCauldeonPr0Procedure.class, WorkshopGrindPr0Procedure.class}, remap = false)
abstract class WorkshopTransientMixin {
    @Inject(method = "execute", at = @At("RETURN"))
    private static void pd$release(CallbackInfo ci) {
        // 这些过程在服务端同一次调用内完成，不能让原静态字段继续持有成品或掉落实体的栈。
        PasterdreamModVariables.weapon_workshop_item = ItemStack.EMPTY;
    }
}
