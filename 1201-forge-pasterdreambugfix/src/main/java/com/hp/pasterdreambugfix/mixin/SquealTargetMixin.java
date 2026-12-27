package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.pasterdream.procedures.SquealWaveWandPr3Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SquealWaveWandPr3Procedure.class, remap = false)
abstract class SquealTargetMixin {
    @Unique private static final TagKey<EntityType<?>> pd$special =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("pasterdream", "special_entity_tag"));

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/EntityType;is(Lnet/minecraft/tags/TagKey;)Z"))
    private static boolean pd$deferCheck(EntityType<?> primary, TagKey<EntityType<?>> tag) {
        return false;
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean pd$hit(Entity victim, DamageSource source, float amount) {
        return !victim.level().isClientSide && !victim.getType().is(pd$special) && victim.hurt(source, amount);
    }
}
