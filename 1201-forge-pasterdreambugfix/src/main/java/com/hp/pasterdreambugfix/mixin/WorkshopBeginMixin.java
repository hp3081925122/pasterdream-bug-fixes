package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import com.hp.pasterdreambugfix.WorkshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.WorkshopAnvilPr0Procedure;
import net.pasterdream.procedures.WorkshopBlastRecipe0Procedure;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {WorkshopBlastRecipe0Procedure.class, WorkshopAnvilPr0Procedure.class}, remap = false)
abstract class WorkshopBeginMixin {
    @Redirect(method = "execute", at = @At(value = "FIELD", target = WorkshopJob.FIELD, opcode = Opcodes.PUTSTATIC))
    private static void pd$begin(ItemStack input, LevelAccessor world, double x, double y, double z) {
        var machine = world.getBlockEntity(BlockPos.containing(x, y, z));
        ((WorkshopJob) machine).pd$workpiece(input.copyWithCount(1));
        machine.setChanged();
        Pasterdreambugfix.LOGGER.debug("Started workshop job for {} at {}", input.getItem(), machine.getBlockPos());
    }
}
