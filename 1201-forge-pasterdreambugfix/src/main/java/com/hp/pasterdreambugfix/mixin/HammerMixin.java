package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.AreaHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.pasterdream.item.DyedreamHammerItem;

@Mixin(DyedreamHammerItem.class)
abstract class HammerMixin {
    @SuppressWarnings("deprecation")
    @Inject(method = "mineBlock", at = @At("HEAD"), cancellable = true)
    private void pd$mine(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity user,
                         CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(true);
        if (!(world instanceof ServerLevel level) || state.getDestroySpeed(world, pos) <= 0) return;
        int cost = 1;
        if (user instanceof ServerPlayer player && stack.isCorrectToolForDrops(state)) {
            var face = ((BlockHitResult) player.pick(20, 1, false)).getDirection();
            for (int y = -1; y <= 1; y++) {
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        BlockPos target = pos.offset(x, y, z);
                        if (level.hasChunkAt(target.getX(), target.getZ()) && level.getBlockState(target) == state
                                && AreaHarvest.harvest(level, player, stack, target, state, face, false)) cost++;
                    }
                }
            }
        }
        stack.hurtAndBreak(cost, user, who -> who.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }
}
