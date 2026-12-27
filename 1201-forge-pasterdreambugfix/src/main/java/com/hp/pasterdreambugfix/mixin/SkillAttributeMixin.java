package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.EffectAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.pasterdream.procedures.AtkPr0Procedure;
import net.pasterdream.procedures.FishingLootsProcedure;
import net.pasterdream.procedures.TerraSwordPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {AtkPr0Procedure.class, FishingLootsProcedure.class, TerraSwordPr1Procedure.class}, remap = false)
abstract class SkillAttributeMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;getBaseValue()D"))
    private static double pd$withEffects(AttributeInstance attribute) {
        return attribute == null ? 1.0 : EffectAttributes.skillBase(attribute);
    }
}
