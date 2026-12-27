package com.hp.pasterdreambugfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.pasterdream.block.entity.PicnicBasketTileEntity;
import net.pasterdream.block.entity.ShadowChestTileEntity;
import net.pasterdream.block.entity.WindmoorCrateBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PicnicBasketTileEntity.class, ShadowChestTileEntity.class, WindmoorCrateBlockEntity.class})
abstract class LootContainerMixin {
    @Inject(method = "isEmpty", at = @At("HEAD"))
    private void pd$unpackBeforeCheck(CallbackInfoReturnable<Boolean> result) {
        var box = (RandomizableContainerBlockEntity) (Object) this;
        if (box.getLevel() instanceof ServerLevel) box.unpackLootTable(null);
    }
}
