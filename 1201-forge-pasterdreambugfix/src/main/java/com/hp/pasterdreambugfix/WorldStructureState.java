package com.hp.pasterdreambugfix;

import com.hp.pasterdreambugfix.mixin.DoorChunkAccess;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.pasterdream.configuration.PasterdreamConfigCommonConfiguration;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModGameRules;

public final class WorldStructureState extends SavedData {
    private static final String DATA_NAME = "pasterdreambugfix_world_structures";
    private static final String KEY_GENERATED = "generated";
    private static final String DOOR_ID = "shadow_world_door";
    private static final String CRACK_ID = "dyedreamcrack0";
    private static final String SHADOW_SPAWN_ID = "shadow_world_spawn";

    private static final ResourceKey<Level> DYEDREAM_WORLD = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pasterdream", "dyedream_world"));
    private static final ResourceKey<Level> LAMP_SHADOW_WORLD = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("pasterdream", "lamp_shadow_world"));

    private static final ResourceLocation DOOR_TEMPLATE = ResourceLocation.fromNamespaceAndPath("pasterdream", DOOR_ID);
    private static final ResourceLocation CRACK_TEMPLATE = ResourceLocation.fromNamespaceAndPath("pasterdream", CRACK_ID);
    private static final ResourceLocation SHADOW_SPAWN_TEMPLATE = ResourceLocation.fromNamespaceAndPath("pasterdream", SHADOW_SPAWN_ID);

    private final Set<String> generated = new HashSet<>();

    private WorldStructureState() {}

    private static WorldStructureState load(CompoundTag tag) {
        WorldStructureState state = new WorldStructureState();
        ListTag list = tag.getList(KEY_GENERATED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            state.generated.add(list.getString(i));
        }
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String id : generated) {
            list.add(StringTag.valueOf(id));
        }
        tag.put(KEY_GENERATED, list);
        return tag;
    }

    private static WorldStructureState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WorldStructureState::load, WorldStructureState::new, DATA_NAME);
    }

    private boolean has(String id) {
        return generated.contains(id);
    }

    private void mark(String id) {
        if (generated.add(id)) {
            setDirty();
        }
    }

    public static void handleLoad(ServerLevel level) {
        ResourceKey<Level> dimension = level.dimension();
        if (dimension == Level.OVERWORLD) {
            handleOverworld(level);
        } else if (dimension.equals(DYEDREAM_WORLD)) {
            handleDyedreamWorld(level);
        } else if (dimension.equals(LAMP_SHADOW_WORLD)) {
            handleLampShadowWorld(level);
        }
    }

    private static void handleOverworld(ServerLevel level) {
        WorldStructureState state = get(level);
        if (!state.has(DOOR_ID)) {
            GameRules rules = level.getLevelData().getGameRules();
            int rx = rules.getInt(PasterdreamModGameRules.RANDOMCOORDX);
            int rz = rules.getInt(PasterdreamModGameRules.RANDOMCOORDZ);
            boolean rolled = false;
            if (rx == 0 && rz == 0) {
                rules.getRule(PasterdreamModGameRules.RANDOMCOORDX)
                        .set(Mth.nextInt(RandomSource.create(), -100, 100), level.getServer());
                rules.getRule(PasterdreamModGameRules.RANDOMCOORDZ)
                        .set(Mth.nextInt(RandomSource.create(), -100, 100), level.getServer());
                rx = rules.getInt(PasterdreamModGameRules.RANDOMCOORDX);
                rz = rules.getInt(PasterdreamModGameRules.RANDOMCOORDZ);
                rolled = true;
            }
            if (!rolled && level.getGameTime() > 0 && hasDoorCore(level, rx, rz)) {
                state.mark(DOOR_ID);
                Pasterdreambugfix.LOGGER.debug("Detected existing {} in overworld at ({}, -60, {}), skipped overwrite",
                        DOOR_ID, rx * 21 - 22, rz * 21 - 21);
            } else {
                BlockPos pos = new BlockPos(rx * 21 - 22, -60, rz * 21 - 21);
                if (place(level, DOOR_TEMPLATE, pos)) {
                    state.mark(DOOR_ID);
                    Pasterdreambugfix.LOGGER.debug("Generated {} in overworld at {}", DOOR_ID, pos);
                }
            }
        }

        if (Boolean.TRUE.equals(PasterdreamConfigCommonConfiguration.THE_ORIGIN_OF_THE_WORLD_INITIALLY_GENERATED_DYEDREAM_CRACK.get())
                && !state.has(CRACK_ID)) {
            if (level.getGameTime() > 0 && hasCrackCore(level)) {
                state.mark(CRACK_ID);
                Pasterdreambugfix.LOGGER.debug("Detected existing {} in overworld, skipped overwrite", CRACK_ID);
            } else {
                int y = level.canSeeSkyFromBelowWater(new BlockPos(-9, 110, -10)) ? 110 : 160;
                BlockPos pos = new BlockPos(-9, y, -10);
                if (place(level, CRACK_TEMPLATE, pos)) {
                    state.mark(CRACK_ID);
                    Pasterdreambugfix.LOGGER.debug("Generated {} in overworld at {}", CRACK_ID, pos);
                }
            }
        }
    }

    private static void handleDyedreamWorld(ServerLevel level) {
        if (!Boolean.TRUE.equals(PasterdreamConfigCommonConfiguration.DYEDREAM_ORIGIN_SPAWNPOINT.get())) {
            return;
        }
        WorldStructureState state = get(level);
        if (state.has(CRACK_ID)) {
            return;
        }
        if (level.getGameTime() > 0 && hasCrackCore(level)) {
            state.mark(CRACK_ID);
            Pasterdreambugfix.LOGGER.debug("Detected existing {} in dyedream_world, skipped overwrite", CRACK_ID);
            return;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, -9, -9) <= 100 ? 110 : 160;
        BlockPos pos = new BlockPos(-9, y, -10);
        if (place(level, CRACK_TEMPLATE, pos)) {
            state.mark(CRACK_ID);
            Pasterdreambugfix.LOGGER.debug("Generated {} in dyedream_world at {}", CRACK_ID, pos);
        }
    }

    private static void handleLampShadowWorld(ServerLevel level) {
        WorldStructureState state = get(level);
        if (state.has(SHADOW_SPAWN_ID)) {
            return;
        }
        if (level.getGameTime() > 0 && hasShadowSpawnCore(level)) {
            state.mark(SHADOW_SPAWN_ID);
            Pasterdreambugfix.LOGGER.debug("Detected existing {} in lamp_shadow_world, skipped overwrite", SHADOW_SPAWN_ID);
            return;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, -9, -9) <= 100 ? 100 : 150;
        BlockPos pos = new BlockPos(-11, y, -9);
        if (place(level, SHADOW_SPAWN_TEMPLATE, pos)) {
            state.mark(SHADOW_SPAWN_ID);
            Pasterdreambugfix.LOGGER.debug("Generated {} in lamp_shadow_world at {}", SHADOW_SPAWN_ID, pos);
        }
    }

    // 旧存档首次升级时仅探测结构中心的核心方块（最多加载 1 个区块），避免覆盖已有建筑与已解锁灯笼状态。
    private static boolean hasDoorCore(ServerLevel level, int rx, int rz) {
        int x = rx * 21;
        int z = rz * 21;
        return level.getBlockState(new BlockPos(x, -39, z)).is(PasterdreamModBlocks.TRUE_SHADOW_BED.get())
                || level.getBlockState(new BlockPos(x, -37, z)).is(PasterdreamModBlocks.TWILIGHT_LANTERN.get());
    }

    private static boolean hasCrackCore(ServerLevel level) {
        return level.getBlockState(new BlockPos(0, 118, -3)).is(PasterdreamModBlocks.DYEDREAM_CRACK.get())
                || level.getBlockState(new BlockPos(0, 168, -3)).is(PasterdreamModBlocks.DYEDREAM_CRACK.get());
    }

    private static boolean hasShadowSpawnCore(ServerLevel level) {
        return level.getBlockState(new BlockPos(0, 106, 0)).is(PasterdreamModBlocks.TWILIGHT_LANTERN.get())
                || level.getBlockState(new BlockPos(0, 156, 0)).is(PasterdreamModBlocks.TWILIGHT_LANTERN.get());
    }

    private static boolean place(ServerLevel level, ResourceLocation templateId, BlockPos pos) {
        StructureTemplate template = level.getStructureManager().getOrCreate(templateId);
        if (template == null) {
            return false;
        }
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(false);
        if (DOOR_TEMPLATE.equals(templateId) && level.dimension() == Level.OVERWORLD
                && level.getGameTime() > 0 && level.getServer().isSameThread() && level.getServer().isSingleplayer()
                && Pasterdreambugfix.prefetchShadowDoor() && pos.getY() == -60
                && level.getChunkSource() instanceof DoorChunkAccess requests) {
            // 仅预取原版满包围盒暗影门。其他模板和替换尺寸的数据包沿用正常放置流程。
            var size = template.getSize();
            if (size.getX() == 45 && size.getY() == 42 && size.getZ() == 45) {
                int maxX = (pos.getX() + size.getX() - 1) >> 4;
                int maxZ = (pos.getZ() + size.getZ() - 1) >> 4;
                int count = 0;
                for (int x = pos.getX() >> 4; x <= maxX; x++) {
                    for (int z = pos.getZ() >> 4; z <= maxZ; z++) {
                        requests.pd$requestDoorChunk(x, z, ChunkStatus.FULL, true);
                        count++;
                    }
                }
                Pasterdreambugfix.LOGGER.debug("Requested {} chunks before placing shadow door at {}", count, pos);
            }
        }
        return template.placeInWorld(level, pos, pos, settings, level.random, 3);
    }
}
