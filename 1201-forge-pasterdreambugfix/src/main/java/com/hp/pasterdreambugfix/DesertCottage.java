package com.hp.pasterdreambugfix;

import com.hp.pasterdreambugfix.mixin.VillagePoolAccess;
import com.hp.pasterdreambugfix.mixin.VillageTemplateAccess;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.List;

public final class DesertCottage extends SinglePoolElement {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("pasterdream", "desert_cottage_0");
    private static final BlockPos DOOR = new BlockPos(1, 1, 4);

    private DesertCottage() {
        super(Either.left(ID), Holder.direct(new StructureProcessorList(List.of())), StructureTemplatePool.Projection.RIGID);
    }

    private static boolean isCottage(StructurePoolElement piece) {
        return piece instanceof VillageTemplateAccess access && access.pd$template().left().filter(ID::equals).isPresent();
    }

    public static void register(StructureTemplatePool pool, int weight) {
        if (weight == 0) return;
        if (pool == null) {
            Pasterdreambugfix.LOGGER.warn("Missing minecraft:village/desert/houses, skipping {}", ID);
            return;
        }
        var access = (VillagePoolAccess) pool;
        if (access.pd$entries().stream().anyMatch(pair -> isCottage(pair.getFirst()))
                || access.pd$expanded().stream().anyMatch(DesertCottage::isCottage)) return;

        // 同时保留其他模组对两份列表的修改，避免清空不可变列表或重建时丢失条目。
        var entries = new ArrayList<>(access.pd$entries());
        var expanded = new ObjectArrayList<>(access.pd$expanded());
        var cottage = new DesertCottage();
        entries.add(Pair.of(cottage, weight));
        for (int i = 0; i < weight; i++) expanded.add(cottage);
        access.pd$setEntries(entries);
        access.pd$setExpanded(expanded);
        access.pd$setMaxSize(Integer.MIN_VALUE);
        Pasterdreambugfix.LOGGER.debug("Registered {} in desert village houses with weight {} of {}", ID, weight, pool.size());
    }

    @Override
    public List<StructureBlockInfo> getShuffledJigsawBlocks(StructureTemplateManager manager, BlockPos origin,
            Rotation rotation, RandomSource random) {
        var joints = super.getShuffledJigsawBlocks(manager, origin, rotation, random);
        if (!joints.isEmpty()) return joints;

        // 两版原模板仅有西向木门。只在村庄拼接时提供门外的虚拟接口，保留数据包自带的拼图。
        var doors = manager.getOrCreate(ID).filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JUNGLE_DOOR);
        if (doors.stream().noneMatch(door -> DOOR.equals(door.pos()) && door.state().getValue(DoorBlock.FACING) == Direction.WEST)) {
            return joints;
        }
        var tag = new CompoundTag();
        tag.putString("name", "minecraft:building_entrance");
        tag.putString("target", "minecraft:building_entrance");
        tag.putString("pool", "minecraft:empty");
        tag.putString("joint", "aligned");
        tag.putString("final_state", "minecraft:structure_void");
        var state = Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.WEST_UP);
        return List.of(new StructureBlockInfo(origin.offset(DOOR.west().rotate(rotation)), state.rotate(rotation), tag));
    }
}
