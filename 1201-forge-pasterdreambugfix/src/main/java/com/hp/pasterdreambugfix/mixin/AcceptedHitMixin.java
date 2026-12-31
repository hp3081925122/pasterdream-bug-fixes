package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.Pasterdreambugfix;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.pasterdream.entity.AaroncosLefthand0Entity;
import net.pasterdream.entity.AaroncosRighthand0Entity;
import net.pasterdream.entity.BasaltSnailEntity;
import net.pasterdream.entity.BlackBeetleMotherEntity;
import net.pasterdream.entity.CrazyTerrorbeakEntity;
import net.pasterdream.entity.HighvoltageThundercloudEntity;
import net.pasterdream.entity.JellyfishEntity;
import net.pasterdream.entity.ShadowGolemEntity;
import net.pasterdream.entity.ShadowHandEntity;
import net.pasterdream.entity.ShadowSquealGhost0Entity;
import net.pasterdream.entity.TerrorbeakEntity;
import net.pasterdream.entity.ThundercloudEntity;
import net.pasterdream.procedures.AaroncosLefthandSkillSwordProcedure;
import net.pasterdream.procedures.AaroncosRighthandSkillTunetotemProcedure;
import net.pasterdream.procedures.BasaltSnailPr0Procedure;
import net.pasterdream.procedures.BlackBeetleMotherPr0Procedure;
import net.pasterdream.procedures.CrazyTerrorbeakPr2Procedure;
import net.pasterdream.procedures.HighvoltageThundercloudPr1Procedure;
import net.pasterdream.procedures.JellyfishPr1Procedure;
import net.pasterdream.procedures.ShadowGolemPr1Procedure;
import net.pasterdream.procedures.ShadowHandPr0Procedure;
import net.pasterdream.procedures.ShadowSquealGhost0Pr0Procedure;
import net.pasterdream.procedures.TerrorbeakPr2Procedure;
import net.pasterdream.procedures.ThundercloudPr1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        AaroncosLefthand0Entity.class,
        AaroncosRighthand0Entity.class,
        BasaltSnailEntity.class,
        BlackBeetleMotherEntity.class,
        CrazyTerrorbeakEntity.class,
        HighvoltageThundercloudEntity.class,
        JellyfishEntity.class,
        ShadowGolemEntity.class,
        ShadowHandEntity.class,
        ShadowSquealGhost0Entity.class,
        TerrorbeakEntity.class,
        ThundercloudEntity.class
})
abstract class AcceptedHitMixin {
    // 每种实体只有一个前置回调，统一移到伤害被接受之后，保留原方法的免疫规则。
    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/AaroncosLefthandSkillSwordProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferAaroncosLefthand0(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/AaroncosRighthandSkillTunetotemProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferAaroncosRighthand0(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/BasaltSnailPr0Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferBasaltSnail(LevelAccessor level, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/BlackBeetleMotherPr0Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferBlackBeetleMother(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/CrazyTerrorbeakPr2Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferCrazyTerrorbeak(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/HighvoltageThundercloudPr1Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void pd$deferHighvoltageThundercloud(LevelAccessor level, double x, double y, double z) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/JellyfishPr1Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void pd$deferJellyfish(LevelAccessor level, double x, double y, double z) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/ShadowGolemPr1Procedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferShadowGolem(Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/ShadowHandPr0Procedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferShadowHand(Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/ShadowSquealGhost0Pr0Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferShadowSquealGhost0(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/TerrorbeakPr2Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V"))
    private void pd$deferTerrorbeak(LevelAccessor level, double x, double y, double z, Entity mob) {}

    @Group(name = "pd$reaction", min = 1, max = 1)
    @Redirect(method = "hurt", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/pasterdream/procedures/ThundercloudPr1Procedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void pd$deferThundercloud(LevelAccessor level, double x, double y, double z) {}

    @Inject(method = "hurt", at = @At("RETURN"))
    private void pd$react(DamageSource source, float amount, CallbackInfoReturnable<Boolean> result) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!result.getReturnValue() || entity.level().isClientSide || !entity.isAlive()
                || amount <= 0 || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (entity instanceof AaroncosLefthand0Entity) {
            AaroncosLefthandSkillSwordProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof AaroncosRighthand0Entity) {
            AaroncosRighthandSkillTunetotemProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof BasaltSnailEntity) {
            BasaltSnailPr0Procedure.execute(entity.level(), entity);
        } else if (entity instanceof BlackBeetleMotherEntity) {
            BlackBeetleMotherPr0Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof CrazyTerrorbeakEntity) {
            CrazyTerrorbeakPr2Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof HighvoltageThundercloudEntity && Pasterdreambugfix.thundercloudRetaliation()) {
            HighvoltageThundercloudPr1Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        } else if (entity instanceof JellyfishEntity) {
            JellyfishPr1Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        } else if (entity instanceof ShadowGolemEntity) {
            ShadowGolemPr1Procedure.execute(entity);
        } else if (entity instanceof ShadowHandEntity) {
            ShadowHandPr0Procedure.execute(entity);
        } else if (entity instanceof ShadowSquealGhost0Entity) {
            ShadowSquealGhost0Pr0Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof TerrorbeakEntity) {
            TerrorbeakPr2Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
        } else if (entity instanceof ThundercloudEntity && Pasterdreambugfix.thundercloudRetaliation()) {
            ThundercloudPr1Procedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        }
    }
}
