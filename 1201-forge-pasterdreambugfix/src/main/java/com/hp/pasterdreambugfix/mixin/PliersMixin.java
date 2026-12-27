package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.AreaHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.init.PasterdreamModSounds;
import net.pasterdream.item.PliersItem;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PliersItem.class)
abstract class PliersMixin {
    @Redirect(method = "mineBlock", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/PliersPr2Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void pd$deferDrop(LevelAccessor world, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (world instanceof ServerLevel level && level.getBlockState(pos).is(AreaHarvest.PLANTS)) {
            level.playSound(null, pos, PasterdreamModSounds.PLIERS0.get(), SoundSource.PLAYERS, 0.5F, 1F);
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void pd$pluck(UseOnContext context, CallbackInfoReturnable<InteractionResult> result) {
        var user = context.getPlayer();
        if (user == null || !user.isShiftKeyDown()) return;
        BlockPos pos = context.getClickedPos();
        var state = context.getLevel().getBlockState(pos);
        if (!state.is(AreaHarvest.PLANTS)) return;
        result.setReturnValue(InteractionResult.SUCCESS);
        if (!(context.getLevel() instanceof ServerLevel level) || !(user instanceof ServerPlayer player)) return;
        var stack = context.getItemInHand();
        if (!AreaHarvest.harvest(level, player, stack, pos, state, context.getClickedFace(), true)) {
            result.setReturnValue(InteractionResult.FAIL);
            return;
        }
        stack.hurtAndBreak(1, player, who -> who.broadcastBreakEvent(context.getHand()));
        level.playSound(null, pos, PasterdreamModSounds.PLIERS0.get(), SoundSource.PLAYERS, 0.5F, 1F);
    }
}
