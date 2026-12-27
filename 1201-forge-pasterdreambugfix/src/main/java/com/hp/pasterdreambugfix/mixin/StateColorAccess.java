package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.BlockStateBase.class)
public interface StateColorAccess {
    @Accessor("mapColor")
    MapColor pd$getColor();

    @Mutable
    @Accessor("mapColor")
    void pd$setColor(MapColor value);
}
