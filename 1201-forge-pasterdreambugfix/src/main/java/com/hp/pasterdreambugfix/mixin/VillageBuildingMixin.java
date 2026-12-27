package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.DesertCottage;
import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.pasterdream.world.VillageBuildingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VillageBuildingHelper.class, remap = false)
abstract class VillageBuildingMixin {
    @Inject(method = "registerBuild", at = @At("HEAD"), cancellable = true)
    private static void pd$registerCottage(StructureTemplatePool pool, String building, int weight, CallbackInfo ci) {
        if (!DesertCottage.ID.toString().equals(building)) return;
        ci.cancel();
        DesertCottage.register(pool, Pasterdreambugfix.COTTAGE_WEIGHT.get());
    }
}
