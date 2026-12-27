package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {
        net.pasterdream.block.entity.AaroncosHandChestTileEntity.class,
        net.pasterdream.block.entity.AaroncoshandspawnblockTileEntity.class,
        net.pasterdream.block.entity.BirdsNestTileEntity.class,
        net.pasterdream.block.entity.BrokenShadowDungeonProtalTileEntity.class,
        net.pasterdream.block.entity.Claypan1BlockEntity.class,
        net.pasterdream.block.entity.DesertHeroTombTileEntity.class,
        net.pasterdream.block.entity.DreamAccumulatorTileEntity.class,
        net.pasterdream.block.entity.DreamCauldronTileEntity.class,
        net.pasterdream.block.entity.DreamSpawner0BlockEntity.class,
        net.pasterdream.block.entity.DyedreamCrackBlockEntity.class,
        net.pasterdream.block.entity.DyedreamDeskBlockEntity.class,
        net.pasterdream.block.entity.EcologyGlassJarTileEntity.class,
        net.pasterdream.block.entity.FireflyGlassJarTileEntity.class,
        net.pasterdream.block.entity.FireflyNestBlockEntity.class,
        net.pasterdream.block.entity.ForcedTowerTileEntity.class,
        net.pasterdream.block.entity.GoldenFoxSculptureTileEntity.class,
        net.pasterdream.block.entity.GuardBlockBlockEntity.class,
        net.pasterdream.block.entity.GuardCrystalTileEntity.class,
        net.pasterdream.block.entity.LifeCrystalTileEntity.class,
        net.pasterdream.block.entity.LightFireflyGlassJarTileEntity.class,
        net.pasterdream.block.entity.LostSwordBlockBlockEntity.class,
        net.pasterdream.block.entity.MeltdreamChestOpenTileEntity.class,
        net.pasterdream.block.entity.MeltdreamChestTileEntity.class,
        net.pasterdream.block.entity.PicnicBasketTileEntity.class,
        net.pasterdream.block.entity.QymDoll0TileEntity.class,
        net.pasterdream.block.entity.ResearchTableTileEntity.class,
        net.pasterdream.block.entity.RestrainmoveBlockBlockEntity.class,
        net.pasterdream.block.entity.ShadowBedBlockEntity.class,
        net.pasterdream.block.entity.ShadowBlastFurnaceTileEntity.class,
        net.pasterdream.block.entity.ShadowBrazierTileEntity.class,
        net.pasterdream.block.entity.ShadowChestTileEntity.class,
        net.pasterdream.block.entity.ShadowDeskBlockEntity.class,
        net.pasterdream.block.entity.ShadowDungeonPortalTileEntity.class,
        net.pasterdream.block.entity.ShadowTrap0TileEntity.class,
        net.pasterdream.block.entity.ShadowVortexTileEntity.class,
        net.pasterdream.block.entity.StructureBlock0BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock10BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock11BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock12BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock13BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock14BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock15BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock16BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock17BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock18BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock19BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock1BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock20BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock21BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock22BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock23BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock2BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock3BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock4BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock5BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock6BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock7BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock8BlockEntity.class,
        net.pasterdream.block.entity.StructureBlock9BlockEntity.class,
        net.pasterdream.block.entity.TheEndlessBookOfDreamSeekersTileEntity.class,
        net.pasterdream.block.entity.TrueShadowBedBlockEntity.class,
        net.pasterdream.block.entity.TwilightLanternTileEntity.class,
        net.pasterdream.block.entity.UuzDoll0TileEntity.class,
        net.pasterdream.block.entity.WeaponTableTileEntity.class,
        net.pasterdream.block.entity.WeaponWorkshopTileEntity.class,
        net.pasterdream.block.entity.WindKnightSpawnblock0TileEntity.class,
        net.pasterdream.block.entity.WindKnightSpawnblock1TileEntity.class,
        net.pasterdream.block.entity.WindKnightSpawnblock2TileEntity.class,
        net.pasterdream.block.entity.WindKnightSpawnblock3TileEntity.class,
        net.pasterdream.block.entity.WindKnightSpawnblock4TileEntity.class,
        net.pasterdream.block.entity.WindmoorCrateBlockEntity.class,
        net.pasterdream.block.entity.WorkshopAnvilBlockEntity.class,
        net.pasterdream.block.entity.WorkshopBlastBlockEntity.class,
        net.pasterdream.block.entity.WorkshopCauldeonBlockEntity.class,
        net.pasterdream.block.entity.WorkshopGrindBlockEntity.class
})
abstract class ContainerNameMixin {
    @Inject(method = {"getDefaultName", "getDisplayName"}, at = @At("HEAD"), cancellable = true)
    private void pd$name(CallbackInfoReturnable<Component> result) {
        var container = (BaseContainerBlockEntity) (Object) this;
        var name = container.getCustomName();
        result.setReturnValue(name != null ? name : container.getBlockState().getBlock().getName());
    }
}
