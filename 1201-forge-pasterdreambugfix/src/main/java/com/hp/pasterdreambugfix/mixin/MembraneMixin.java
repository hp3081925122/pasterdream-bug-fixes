package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.procedures.LightMossPhantomMembranePr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightMossPhantomMembranePr0Procedure.class, remap = false)
abstract class MembraneMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$repair(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack stack, CallbackInfo ci) {
        ci.cancel();
        if (world.isClientSide() || !(entity instanceof LivingEntity wearer) || stack.isEmpty()) return;
        var tag = stack.getOrCreateTag();
        double time = tag.getDouble("time");
        tag.putDouble("time", time >= 60 ? 0 : time + 1);
        if (time < 60) return;
        var chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(Items.ELYTRA) || !chest.isDamaged()) return;
        int amount = world.getMaxLocalRawBrightness(BlockPos.containing(x, y, z)) >= 7 ? 2 : 1;
        chest.setDamageValue(Math.max(0, chest.getDamageValue() - amount));
    }
}
