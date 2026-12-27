package com.hp.pasterdreambugfix;

import net.minecraft.world.level.material.MapColor;

// 使用顶面或主纹理可见像素均色匹配原版色卡，排除使用空气纹理的占位方块。
final class BlockColors {
    private BlockColors() {}

    static MapColor lookup(String id) {
        return switch (id) {
            case "ecology_glass_jar", "firefly_glass_jar", "wind_knight_spawnblock_0", "ice_bud_0",
                 "shadow_fissure_3", "chiseled_cyan_stone_bricks", "windmoor_planks", "windmoor_stairs",
                 "windmoor_slab", "windmoor_fence", "windmoor_fence_gate", "windmoor_door",
                 "windmoor_trapdoor", "windmoor_pressure_plate", "windmoor_button",
                 "windrunner_crystal_block", "aaroncos_arena_portals", "light_firefly_glass_jar",
                 "wind_knight_spawnblock_1", "wind_knight_spawnblock_2", "wind_knight_spawnblock_3",
                 "wind_knight_spawnblock_4" -> MapColor.CLAY;
            case "twilight_lantern", "shadow_chest", "shadow_blast_furnace_core", "shadow_blast_furnace",
                 "shadow_dungeon_door_0", "shadowdungeondoor_2", "shadow_trap_0", "shadow_brazier",
                 "aaroncos_hand_chest", "shadow_block", "thick_shadow_block", "shadow_stone",
                 "shadow_stone_brick", "shadow_stone_brick_stairs", "shadow_stone_brick_wall",
                 "shadow_stone_brick_slab", "shadow_stone_bricks", "shadow_stone_bricks_stairs",
                 "shadow_stone_bricks_slab", "shadow_stone_bricks_wall", "shadow_stone_tiles",
                 "shadow_stone_tiles_stairs", "shadow_stone_tiles_slab", "shadow_stone_tiles_wall",
                 "cracked_shadow_stone_brick", "chiseled_shadow_stone_brick", "shadow_hyphae",
                 "blackmetal_block", "shadow_dungeon_block_0", "shadow_dungeon_block_1",
                 "shadow_arena_block_0", "shadow_vortex" -> MapColor.COLOR_BLACK;
            case "congeal_wind_block" -> MapColor.COLOR_CYAN;
            case "dark_cloud", "shadow_stem", "stripped_shadow_stem", "shadow_planks_door" -> MapColor.COLOR_GRAY;
            case "christmas_lights" -> MapColor.COLOR_LIGHT_GRAY;
            case "calle_card_block" -> MapColor.COLOR_ORANGE;
            case "lightball", "life_crystal", "dyedream_leaves", "dyedream_worldtree_leaves",
                 "dyedream_block", "pinkslime_block", "pinkagaric_0", "pinkagaric_3", "dyedream_ice",
                 "dyedream_packed_ice", "dyedream_bud_0", "dyedream_bud_1", "dyedream_bud_2",
                 "dyedream_bud_block", "dyedream_bud_stairs", "dyedream_bud_slab", "dyedream_bud_wall",
                 "dyedream_seagrass" -> MapColor.COLOR_PINK;
            case "charged_amethyst_block" -> MapColor.COLOR_PURPLE;
            case "starcall_crack" -> MapColor.CRIMSON_HYPHAE;
            case "guard_crystal", "shadow_dungeon_key_0", "shadow_dungeon_key_1", "guard_block", "fig_vine" -> MapColor.DEEPSLATE;
            case "clarity_glass", "carve_clarity_glass", "clarity_glasspane", "carve_clarity_glasspane",
                 "breakwind_curtain" -> MapColor.DIAMOND;
            case "claypan_0", "claypan_2" -> MapColor.DIRT;
            case "windiron_bars" -> MapColor.GLOW_LICHEN;
            case "icestone" -> MapColor.ICE;
            case "windmoor_crate", "dyedream_planks_pane", "dyedream_planks_trapdoor",
                 "shadow_shroomlight", "mossy_cyan_stone_bricks", "mossy_cyan_stone_brick_stairs",
                 "mossy_cyan_stone_brick_slab", "mossy_cyan_stone_brick_wall" -> MapColor.METAL;
            case "research_table" -> MapColor.PODZOL;
            case "qym_doll_0", "uuz_doll_0", "dream_cauldron", "birds_nest", "dyedreamquartz_block",
                 "smooth_dyedreamquartz_block", "bricks_dyedreamquartz_block",
                 "pillar_dyedreamquartz_block", "chiseled_dyedreamquartz_block",
                 "dyedreamquartz_block_stairs", "dyedreamquartz_block_slab", "dyedreamquartz_block_wall",
                 "cloud", "polished_calcite", "polished_calcite_stairs", "polished_calcite_slab",
                 "polished_calcite_wall", "calcite_tiles", "calcite_tiles_stairs", "calcite_tiles_slab",
                 "calcite_tiles_wall", "salt_block", "shadow_light_0", "shadow_fissure_4",
                 "shadow_fissure_5", "white_sand", "aaroncoshandspawnblock", "angel_block" -> MapColor.QUARTZ;
            case "the_endless_book_of_dream_seekers", "picnic_basket" -> MapColor.RAW_IRON;
            case "desert_hero_tomb" -> MapColor.SAND;
            case "pebble_0", "lost_sword_block", "broken_shadow_dungeon_protal", "shadow_dungeon_portal",
                 "deepslate_titanium_ore" -> MapColor.STONE;
            case "dyedream_crack", "restrainmove_block" -> MapColor.TERRACOTTA_BLUE;
            case "weapon_workshop", "shadow_desk", "soul_ore", "stripped_shadow_hyphae",
                 "windmoor_leaves_1", "structure_block_0", "structure_block_1", "structure_block_2",
                 "structure_block_3", "structure_block_4", "structure_block_5", "structure_block_6",
                 "structure_block_7", "structure_block_8", "structure_block_9", "structure_block_10",
                 "structure_block_11", "structure_block_12", "structure_block_13", "structure_block_14",
                 "structure_block_15", "structure_block_16", "structure_block_17", "structure_block_18",
                 "structure_block_19", "structure_block_20", "structure_block_21", "structure_block_22",
                 "structure_block_23" -> MapColor.TERRACOTTA_CYAN;
            case "shadowcandle", "clay_pot_0", "weapon_table", "shadow_bed", "shadow_nylium",
                 "shadow_wart_block", "shadow_planks", "shadow_planks_stairs", "shadow_planks_slab",
                 "shadow_planks_fence", "shadow_planks_fencegate", "shadow_planks_pane",
                 "shadow_planks_trapdoor", "shadow_planks_pressure_plate", "shadow_planks_button",
                 "rust_black_metal_block", "rust_black_metal_block_wall", "rust_black_metal_block_bars",
                 "armor_wreck_block_0", "armor_wreck_block_1", "armor_wreck_block_2",
                 "armor_wreck_block_3", "armor_wreck_block_4", "shadow_dungeon_block_2",
                 "shadow_dungeon_block_3", "shadow_dungeon_block_4", "shadow_dungeon_block_5",
                 "shadow_dungeon_block_6", "loose_shadow_dungeon_block", "shadowshelf_0", "shadowshelf_1",
                 "shadowshelf_2", "shadowshelf_3", "true_shadow_bed" -> MapColor.TERRACOTTA_GRAY;
            case "claypan_1" -> MapColor.TERRACOTTA_LIGHT_GRAY;
            case "moltengold_ore" -> MapColor.TERRACOTTA_ORANGE;
            case "dyedream_planks_door", "pinkagaric_1", "pinkagaric_2" -> MapColor.TERRACOTTA_WHITE;
            case "forced_tower", "moltengold_block" -> MapColor.TERRACOTTA_YELLOW;
            case "dream_spawner_0", "dream_spawner_1" -> MapColor.WARPED_HYPHAE;
            case "windmoor_leaves_0", "windmoor_leaves_2" -> MapColor.WARPED_STEM;
            case "meltdream_chest", "meltdream_chest_open", "dream_accumulator", "dyedream_desk",
                 "firefly_nest", "golden_fox_sculpture", "dyedream_dirt", "dyedream_sand", "dyedream_log",
                 "dyedream_wood", "dyedream_planks", "dyedream_planks_stairs", "dyedream_planks_slab",
                 "dyedream_planks_fence", "dyedream_planks_fencegate", "dyedream_planks_pressure_plate",
                 "dyedream_planks_button", "dyedreamquartz_ore", "dyedreamdust_ore", "amber_candy_ore",
                 "big_bubble", "dyedream_lartern", "dyedream_glass", "dyedream_glasspane",
                 "carve_dyedream_glass", "carve_dyedream_glasspane", "gold_carve_dyedream_glass",
                 "gold_carve_dyedream_glasspane", "titanium_ore", "raw_titanium_block", "titanium_block",
                 "shadow_fissure_0", "shadow_fissure_1", "shadow_fissure_2", "cyan_stone", "thick_cloud",
                 "windmoor_log", "windmoor_wood", "cyan_stone_bricks", "cyan_stone_brick_stairs",
                 "cyan_stone_brick_slab", "cyan_stone_brick_wall", "cyan_stone_pillar",
                 "cyan_stone_pressure_plate", "cyan_stone_button", "frame_clarity_glass",
                 "frame_clarity_glasspane", "stripped_windmoor_log", "stripped_windmoor_wood",
                 "windrunner_crystal_ore", "congeal_wind_ore", "wind_iron_block",
                 "ejection_pressure_plate", "ejection_pressure_block", "small_stone_spirit_block" -> MapColor.WOOL;
            default -> MapColor.NONE;
        };
    }
}
