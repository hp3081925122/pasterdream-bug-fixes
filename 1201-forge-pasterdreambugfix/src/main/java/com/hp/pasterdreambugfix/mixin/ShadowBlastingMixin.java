package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.item.crafting.Recipe;
import net.pasterdream.block.entity.ShadowBlastFurnaceTileEntity;
import net.pasterdream.recipes.dark_smithing.ShadowBlastFurnaceRecipe;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShadowBlastFurnaceRecipe.class)
abstract class ShadowBlastingMixin implements Recipe<ShadowBlastFurnaceTileEntity> {
    // 专用熔炉有自己的配方界面，原版配方书没有这种分类。
    @Override
    public boolean isSpecial() {
        return true;
    }
}
