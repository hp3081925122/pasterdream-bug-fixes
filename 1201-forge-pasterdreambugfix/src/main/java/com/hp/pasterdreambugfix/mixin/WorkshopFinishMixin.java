package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.WorkshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.WorkshopAnvilPr1Procedure;
import net.pasterdream.procedures.WorkshopBlastRecipe0Procedure;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {WorkshopBlastRecipe0Procedure.class, WorkshopAnvilPr1Procedure.class}, remap = false)
abstract class WorkshopFinishMixin {
    @Redirect(method = "execute", at = @At(value = "FIELD", target = WorkshopJob.FIELD, opcode = Opcodes.GETSTATIC))
    private static ItemStack pd$read(LevelAccessor world, double x, double y, double z) {
        var machine = world.getBlockEntity(BlockPos.containing(x, y, z));
        var pending = ((WorkshopJob) machine).pd$workpiece();
        // 锻炉开炉前读取输入的副本，结算时开关已复位但加工件仍在。
        return pending.isEmpty() ? ((Container) machine).getItem(0).copy() : pending;
    }
}
