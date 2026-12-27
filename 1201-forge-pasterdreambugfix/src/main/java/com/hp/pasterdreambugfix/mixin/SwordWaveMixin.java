package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.configuration.PasterdreamConfigCommonConfiguration;
import net.pasterdream.init.PasterdreamModEntities;
import net.pasterdream.init.PasterdreamModSounds;
import net.pasterdream.procedures.TerraSwordPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TerraSwordPr0Procedure.class, remap = false)
abstract class SwordWaveMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void pd$wave(LevelAccessor world, double x, double y, double z, Entity owner, ItemStack stack, CallbackInfo ci) {
        if (PasterdreamConfigCommonConfiguration.BAN_TERRA_SWORD.get()) return;
        ci.cancel();
        if (!(world instanceof ServerLevel level) || owner == null || !stack.hasTag()) return;
        var data = stack.getTag();
        int stage = data.getInt("skill");
        if (stage < 1 || stage > 3) return;
        var look = owner.getLookAngle();
        var wave = PasterdreamModEntities.TERRASWORD_WAVE.get().spawn(level,
                BlockPos.containing(x + look.x, y + 1.5, z + look.z), MobSpawnType.MOB_SUMMONED);
        if (wave != null) {
            wave.setYRot(owner.getYRot());
            wave.setYBodyRot(owner.getYRot());
            wave.setYHeadRot(owner.getYRot());
            wave.setXRot(owner.getXRot());
            wave.setDeltaMovement(look.x * 2, look.y * 2, look.z * 2);
            // 只初始化本次生成的剑气，避免覆盖身旁另一位玩家的伤害和动画。
            wave.setAnimation(Integer.toString(stage));
            wave.getPersistentData().putDouble("paster_atk", data.getDouble("paster_atk") * (stage == 3 ? 2 : 1));
        }
        level.playSound(null, BlockPos.containing(x, y, z), PasterdreamModSounds.SWORD_WAVE.get(),
                SoundSource.PLAYERS, stage == 1 ? 0.8F : stage == 2 ? 0.9F : 1F,
                stage == 1 ? 1F : stage == 2 ? 1.2F : 1.4F);
        PasterdreamMod.queueServerWork(1, () -> {
            if (!stack.isEmpty()) stack.getOrCreateTag().putDouble("skill", stage == 3 ? 0 : stage + 1);
        });
    }
}
