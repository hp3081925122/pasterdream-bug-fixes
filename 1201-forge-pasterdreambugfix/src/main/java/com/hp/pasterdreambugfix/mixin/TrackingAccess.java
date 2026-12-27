package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.ToIntFunction;

@Mixin(EntityType.class)
public interface TrackingAccess {
    @Mutable
    @Accessor("clientTrackingRange")
    void pd$setRange(int range);

    @Mutable
    @Accessor(value = "trackingRangeSupplier", remap = false)
    void pd$setSupplier(ToIntFunction<EntityType<?>> supplier);
}
