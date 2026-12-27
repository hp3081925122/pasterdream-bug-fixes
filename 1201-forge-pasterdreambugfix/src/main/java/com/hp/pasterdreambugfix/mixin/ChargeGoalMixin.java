package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {
        "net.pasterdream.entity.AaroncosLefthand0Entity$2",
        "net.pasterdream.entity.ShadowGhostEntity$1",
        "net.pasterdream.entity.ShadowHandEntity$1",
        "net.pasterdream.entity.ShadowSquealGhost0Entity$2",
        "net.pasterdream.entity.ShadowSquealGhostEntity$2"
})
abstract class ChargeGoalMixin extends Goal {
    @Unique private Mob pd$attacker;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void pd$captureMob(@Coerce Mob attacker, CallbackInfo ci) {
        pd$attacker = attacker;
    }

    @Inject(method = {"start", "tick"}, at = @At("HEAD"), cancellable = true)
    private void pd$checkTarget(CallbackInfo ci) {
        var target = pd$attacker.getTarget();
        if (target == null || !target.isAlive()) ci.cancel();
    }
}
