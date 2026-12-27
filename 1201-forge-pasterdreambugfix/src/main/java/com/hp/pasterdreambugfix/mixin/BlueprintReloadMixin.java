package com.hp.pasterdreambugfix.mixin;

import net.minecraft.resources.ResourceLocation;
import net.pasterdream.event.BluePrintLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = BluePrintLoader.class, remap = false)
abstract class BlueprintReloadMixin {
    @Shadow @Final private static Map<ResourceLocation, BluePrintLoader.BluePrint> BLUE_PRINT_MAP;

    @Inject(method = "applyConfig", at = @At("HEAD"))
    private static void pd$forgetRemoved(Map<ResourceLocation, BluePrintLoader.BluePrint> data, CallbackInfo ci) {
        BLUE_PRINT_MAP.clear();
    }
}
