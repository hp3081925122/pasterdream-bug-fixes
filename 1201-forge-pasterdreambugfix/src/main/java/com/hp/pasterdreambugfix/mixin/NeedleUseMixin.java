package com.hp.pasterdreambugfix.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.PaleBoneneedlePr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PaleBoneneedlePr0Procedure.class, remap = false)
abstract class NeedleUseMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$canReturn(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack stack, CallbackInfo ci) {
        if (entity == null || world.isClientSide() || stack.isEmpty()) {
            ci.cancel();
            return;
        }
        String dimension = entity.level().dimension().location().toString();
        if (!dimension.equals("pasterdream:dyedream_world") && !dimension.equals("pasterdream:lamp_shadow_world")
                && !dimension.equals("pasterdream:aaroncos_arena_world")) ci.cancel();
    }

    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"))
    private static Item pd$cooldown(ItemStack used) {
        // 骨针只有一点耐久，延迟传送时原物品栈已经为空。
        return PasterdreamModItems.PALE_BONENEEDLE.get();
    }
}
