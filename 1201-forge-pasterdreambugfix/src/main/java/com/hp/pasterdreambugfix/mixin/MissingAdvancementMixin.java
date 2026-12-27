package com.hp.pasterdreambugfix.mixin;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.procedures.AaroncosArenaPortalsPr0Procedure.class,
        net.pasterdream.procedures.AaroncosHandChestPr0Procedure.class,
        net.pasterdream.procedures.AaroncoshandspawnblockPr1Procedure.class,
        net.pasterdream.procedures.AnnouncementProcedure.class,
        net.pasterdream.procedures.BrokenShadowDungeonProtalPr0Procedure.class,
        net.pasterdream.procedures.CalleCard5Pr0Procedure.class,
        net.pasterdream.procedures.DegenerateBodysPr0Procedure.class,
        net.pasterdream.procedures.DreamAccumulatorGuiPr0Procedure.class,
        net.pasterdream.procedures.DreamjuicePr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes10Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes11Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes12Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes13Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes14Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes1Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes2Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes3Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes4Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes5Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes6Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes7Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes8Pr0Procedure.class,
        net.pasterdream.procedures.Dreamnotes9Pr0Procedure.class,
        net.pasterdream.procedures.DyedreamCrackPr1Procedure.class,
        net.pasterdream.procedures.DyedreamWorldPr0Procedure.class,
        net.pasterdream.procedures.FishingLootsProcedure.class,
        net.pasterdream.procedures.FondillusionBuffPr0Procedure.class,
        net.pasterdream.procedures.LampShadowPr1Procedure.class,
        net.pasterdream.procedures.MeltdreamChestPr0Procedure.class,
        net.pasterdream.procedures.MementoPlayerSpawnPr0Procedure.class,
        net.pasterdream.procedures.PaleBoneneedlePr0Procedure.class,
        net.pasterdream.procedures.ResearchTablePr0Procedure.class,
        net.pasterdream.procedures.SculkHeartPr0Procedure.class,
        net.pasterdream.procedures.ShadowBedPr0Procedure.class,
        net.pasterdream.procedures.ShadowDungeonDoorPr2Procedure.class,
        net.pasterdream.procedures.ShadowDungeonPortalPr0Procedure.class,
        net.pasterdream.procedures.ShadowIntrudePr0Procedure.class,
        net.pasterdream.procedures.ShadowNpc0Pr0Procedure.class,
        net.pasterdream.procedures.ShadowSelectEndPr0Procedure.class,
        net.pasterdream.procedures.ShadowSelectEndPr1Procedure.class,
        net.pasterdream.procedures.ShadowSwordPr0Procedure.class,
        net.pasterdream.procedures.ShadowVortexBookPr0Procedure.class,
        net.pasterdream.procedures.SleepPr0Procedure.class,
        net.pasterdream.procedures.TrueShadowBedPr0Procedure.class,
        net.pasterdream.procedures.TwilightLanternPr0Procedure.class,
        net.pasterdream.procedures.WeaponWorkshopGuiPr0Procedure.class,
        net.pasterdream.procedures.WhiteFlowerBodyPr0Procedure.class,
        net.pasterdream.procedures.WhiteSwordPr0Procedure.class
}, remap = false)
abstract class MissingAdvancementMixin {
    // 还要覆盖延迟任务中的查询。缺失进度视作未完成且无可授予条件，不写入玩家记录。
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/PlayerAdvancements;getOrStartProgress(Lnet/minecraft/advancements/Advancement;)Lnet/minecraft/advancements/AdvancementProgress;"))
    private static AdvancementProgress pd$progress(PlayerAdvancements progress, Advancement advancement) {
        return advancement == null ? new AdvancementProgress() : progress.getOrStartProgress(advancement);
    }
}
