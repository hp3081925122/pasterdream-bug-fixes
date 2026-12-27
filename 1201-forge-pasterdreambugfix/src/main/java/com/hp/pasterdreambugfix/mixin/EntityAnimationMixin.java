package com.hp.pasterdreambugfix.mixin;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.pasterdream.init.EntityAnimationFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoEntity;

@Mixin(value = EntityAnimationFactory.class, remap = false)
abstract class EntityAnimationMixin {
    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true)
    private static void pd$filter(LivingEvent.LivingTickEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof GeoEntity)) ci.cancel();
    }
}
