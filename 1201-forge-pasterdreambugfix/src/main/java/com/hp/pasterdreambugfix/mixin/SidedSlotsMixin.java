package com.hp.pasterdreambugfix.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.pasterdream.block.entity.AaroncosHandChestTileEntity;
import net.pasterdream.block.entity.AaroncoshandspawnblockTileEntity;
import net.pasterdream.block.entity.BirdsNestTileEntity;
import net.pasterdream.block.entity.BrokenShadowDungeonProtalTileEntity;
import net.pasterdream.block.entity.Claypan1BlockEntity;
import net.pasterdream.block.entity.DesertHeroTombTileEntity;
import net.pasterdream.block.entity.DreamAccumulatorTileEntity;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import net.pasterdream.block.entity.DyedreamCrackBlockEntity;
import net.pasterdream.block.entity.DyedreamDeskBlockEntity;
import net.pasterdream.block.entity.EcologyGlassJarTileEntity;
import net.pasterdream.block.entity.FireflyGlassJarTileEntity;
import net.pasterdream.block.entity.FireflyNestBlockEntity;
import net.pasterdream.block.entity.ForcedTowerTileEntity;
import net.pasterdream.block.entity.GoldenFoxSculptureTileEntity;
import net.pasterdream.block.entity.GuardBlockBlockEntity;
import net.pasterdream.block.entity.GuardCrystalTileEntity;
import net.pasterdream.block.entity.LifeCrystalTileEntity;
import net.pasterdream.block.entity.LightFireflyGlassJarTileEntity;
import net.pasterdream.block.entity.LostSwordBlockBlockEntity;
import net.pasterdream.block.entity.MeltdreamChestOpenTileEntity;
import net.pasterdream.block.entity.MeltdreamChestTileEntity;
import net.pasterdream.block.entity.PicnicBasketTileEntity;
import net.pasterdream.block.entity.QymDoll0TileEntity;
import net.pasterdream.block.entity.ResearchTableTileEntity;
import net.pasterdream.block.entity.RestrainmoveBlockBlockEntity;
import net.pasterdream.block.entity.ShadowBedBlockEntity;
import net.pasterdream.block.entity.ShadowBrazierTileEntity;
import net.pasterdream.block.entity.ShadowChestTileEntity;
import net.pasterdream.block.entity.ShadowDeskBlockEntity;
import net.pasterdream.block.entity.ShadowDungeonPortalTileEntity;
import net.pasterdream.block.entity.ShadowTrap0TileEntity;
import net.pasterdream.block.entity.ShadowVortexTileEntity;
import net.pasterdream.block.entity.StructureBlock0BlockEntity;
import net.pasterdream.block.entity.StructureBlock10BlockEntity;
import net.pasterdream.block.entity.StructureBlock11BlockEntity;
import net.pasterdream.block.entity.StructureBlock12BlockEntity;
import net.pasterdream.block.entity.StructureBlock13BlockEntity;
import net.pasterdream.block.entity.StructureBlock14BlockEntity;
import net.pasterdream.block.entity.StructureBlock15BlockEntity;
import net.pasterdream.block.entity.StructureBlock16BlockEntity;
import net.pasterdream.block.entity.StructureBlock17BlockEntity;
import net.pasterdream.block.entity.StructureBlock18BlockEntity;
import net.pasterdream.block.entity.StructureBlock19BlockEntity;
import net.pasterdream.block.entity.StructureBlock1BlockEntity;
import net.pasterdream.block.entity.StructureBlock20BlockEntity;
import net.pasterdream.block.entity.StructureBlock21BlockEntity;
import net.pasterdream.block.entity.StructureBlock22BlockEntity;
import net.pasterdream.block.entity.StructureBlock23BlockEntity;
import net.pasterdream.block.entity.StructureBlock2BlockEntity;
import net.pasterdream.block.entity.StructureBlock3BlockEntity;
import net.pasterdream.block.entity.StructureBlock4BlockEntity;
import net.pasterdream.block.entity.StructureBlock5BlockEntity;
import net.pasterdream.block.entity.StructureBlock6BlockEntity;
import net.pasterdream.block.entity.StructureBlock7BlockEntity;
import net.pasterdream.block.entity.StructureBlock8BlockEntity;
import net.pasterdream.block.entity.StructureBlock9BlockEntity;
import net.pasterdream.block.entity.TheEndlessBookOfDreamSeekersTileEntity;
import net.pasterdream.block.entity.TrueShadowBedBlockEntity;
import net.pasterdream.block.entity.TwilightLanternTileEntity;
import net.pasterdream.block.entity.UuzDoll0TileEntity;
import net.pasterdream.block.entity.WeaponTableTileEntity;
import net.pasterdream.block.entity.WeaponWorkshopTileEntity;
import net.pasterdream.block.entity.WindKnightSpawnblock0TileEntity;
import net.pasterdream.block.entity.WindKnightSpawnblock1TileEntity;
import net.pasterdream.block.entity.WindKnightSpawnblock2TileEntity;
import net.pasterdream.block.entity.WindKnightSpawnblock3TileEntity;
import net.pasterdream.block.entity.WindKnightSpawnblock4TileEntity;
import net.pasterdream.block.entity.WindmoorCrateBlockEntity;
import net.pasterdream.block.entity.WorkshopAnvilBlockEntity;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import net.pasterdream.block.entity.WorkshopCauldeonBlockEntity;
import net.pasterdream.block.entity.WorkshopGrindBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        AaroncosHandChestTileEntity.class,
        AaroncoshandspawnblockTileEntity.class,
        BirdsNestTileEntity.class,
        BrokenShadowDungeonProtalTileEntity.class,
        Claypan1BlockEntity.class,
        DesertHeroTombTileEntity.class,
        DreamAccumulatorTileEntity.class,
        DreamCauldronTileEntity.class,
        DreamSpawner0BlockEntity.class,
        DyedreamCrackBlockEntity.class,
        DyedreamDeskBlockEntity.class,
        EcologyGlassJarTileEntity.class,
        FireflyGlassJarTileEntity.class,
        FireflyNestBlockEntity.class,
        ForcedTowerTileEntity.class,
        GoldenFoxSculptureTileEntity.class,
        GuardBlockBlockEntity.class,
        GuardCrystalTileEntity.class,
        LifeCrystalTileEntity.class,
        LightFireflyGlassJarTileEntity.class,
        LostSwordBlockBlockEntity.class,
        MeltdreamChestOpenTileEntity.class,
        MeltdreamChestTileEntity.class,
        PicnicBasketTileEntity.class,
        QymDoll0TileEntity.class,
        ResearchTableTileEntity.class,
        RestrainmoveBlockBlockEntity.class,
        ShadowBedBlockEntity.class,
        ShadowBrazierTileEntity.class,
        ShadowChestTileEntity.class,
        ShadowDeskBlockEntity.class,
        ShadowDungeonPortalTileEntity.class,
        ShadowTrap0TileEntity.class,
        ShadowVortexTileEntity.class,
        StructureBlock0BlockEntity.class,
        StructureBlock10BlockEntity.class,
        StructureBlock11BlockEntity.class,
        StructureBlock12BlockEntity.class,
        StructureBlock13BlockEntity.class,
        StructureBlock14BlockEntity.class,
        StructureBlock15BlockEntity.class,
        StructureBlock16BlockEntity.class,
        StructureBlock17BlockEntity.class,
        StructureBlock18BlockEntity.class,
        StructureBlock19BlockEntity.class,
        StructureBlock1BlockEntity.class,
        StructureBlock20BlockEntity.class,
        StructureBlock21BlockEntity.class,
        StructureBlock22BlockEntity.class,
        StructureBlock23BlockEntity.class,
        StructureBlock2BlockEntity.class,
        StructureBlock3BlockEntity.class,
        StructureBlock4BlockEntity.class,
        StructureBlock5BlockEntity.class,
        StructureBlock6BlockEntity.class,
        StructureBlock7BlockEntity.class,
        StructureBlock8BlockEntity.class,
        StructureBlock9BlockEntity.class,
        TheEndlessBookOfDreamSeekersTileEntity.class,
        TrueShadowBedBlockEntity.class,
        TwilightLanternTileEntity.class,
        UuzDoll0TileEntity.class,
        WeaponTableTileEntity.class,
        WeaponWorkshopTileEntity.class,
        WindKnightSpawnblock0TileEntity.class,
        WindKnightSpawnblock1TileEntity.class,
        WindKnightSpawnblock2TileEntity.class,
        WindKnightSpawnblock3TileEntity.class,
        WindKnightSpawnblock4TileEntity.class,
        WindmoorCrateBlockEntity.class,
        WorkshopAnvilBlockEntity.class,
        WorkshopBlastBlockEntity.class,
        WorkshopCauldeonBlockEntity.class,
        WorkshopGrindBlockEntity.class
})
abstract class SidedSlotsMixin {
    @Unique private int[] pd$slots;

    @Inject(method = "getSlotsForFace", at = @At("HEAD"), cancellable = true)
    private void pd$slots(Direction direction, CallbackInfoReturnable<int[]> cir) {
        int size = ((WorldlyContainer) (Object) this).getContainerSize();
        if (pd$slots == null || pd$slots.length != size) {
            int[] slots = new int[size];
            for (int i = 0; i < size; i++) slots[i] = i;
            pd$slots = slots;
        }
        cir.setReturnValue(pd$slots);
    }
}
