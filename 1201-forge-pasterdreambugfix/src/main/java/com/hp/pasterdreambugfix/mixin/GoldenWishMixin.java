package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.PasterText;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.entity.GoldenFoxEntity;
import net.pasterdream.procedures.GoldenFoxPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GoldenFoxEntity.class)
abstract class GoldenWishMixin {
    @Redirect(method = "mobInteract", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/GoldenFoxPr0Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"))
    private void pd$wish(LevelAccessor world, double x, double y, double z, Entity fox, ItemStack stack,
                         Player player, InteractionHand hand) {
        if (world.isClientSide() || !fox.isAlive()) return;
        GoldenFoxPr0Procedure.execute(world, x, y, z, fox, stack);
        if (fox.isRemoved()) {
            PasterdreamMod.queueServerWork(15, () -> {
                if (!player.isRemoved()) player.displayClientMessage(PasterText.message("金色狐狸在完成了你许下的愿望之后消失了..."), false);
            });
        }
    }
}
