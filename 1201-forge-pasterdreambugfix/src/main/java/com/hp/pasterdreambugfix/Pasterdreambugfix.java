package com.hp.pasterdreambugfix;

import com.hp.pasterdreambugfix.mixin.StateColorAccess;
import com.hp.pasterdreambugfix.mixin.TrackingAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModEntities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Pasterdreambugfix.MOD_ID)
public final class Pasterdreambugfix {
    public static final String MOD_ID = "pasterdreambugfix";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static final PendingWork WORK = new PendingWork();
    public static final ForgeConfigSpec.BooleanValue FIRE_TRAIL;
    public static final ForgeConfigSpec.IntValue SUMMON_LIMIT;
    public static final ForgeConfigSpec.IntValue COTTAGE_WEIGHT;
    public static final ForgeConfigSpec.BooleanValue WORLD_STRUCTURES_ONCE;
    public static final ForgeConfigSpec.BooleanValue PREFETCH_SHADOW_DOOR;
    public static final ForgeConfigSpec.BooleanValue THUNDERCLOUD_RETALIATION;
    public static final ForgeConfigSpec.BooleanValue RESTORE_MELTDREAM_CHEST_LOOT;
    private static final ForgeConfigSpec.IntValue TRACKING;
    private static final ForgeConfigSpec.BooleanValue MAP_COLORS;
    private static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        FIRE_TRAIL = builder.comment("允许业火项链在佩戴者脚下点火，火焰可能蔓延。").define("fireTrail", false);
        TRACKING = builder.comment("实体追踪上限，单位为区块。设为 0 保留原距离，重启生效。").defineInRange("trackingChunks", 10, 0, 64);
        MAP_COLORS = builder.comment("补齐缺失地图色，重启生效。").define("mapColors", true);
        SUMMON_LIMIT = builder.comment("低理智、甲虫母体和尖啸幽灵各自在周围 16 格内的召唤总数上限，0 不限制。")
                .defineInRange("summonLimit", 24, 0, 1024);
        COTTAGE_WEIGHT = builder.comment("沙漠村庄小屋抽取权重。小屋占地较大，默认 10。0 关闭村庄注入，不影响野外小屋，重启生效。")
                .defineInRange("desertCottageWeight", 10, 0, 150);
        WORLD_STRUCTURES_ONCE = builder.comment("仅在每个维度首次加载时生成原模组的固定世界结构（地下暗影门、出生点梦境裂隙与暗影出生点），避免重复进档卡顿及覆盖已有方块与灯笼状态。关闭后恢复每次进档重新放置。")
                .define("worldStructuresOnce", true);
        PREFETCH_SHADOW_DOOR = builder.comment("已有单人存档首次补建地下暗影门时，提前请求模板覆盖的区块。仅在 worldStructuresOnce 开启时生效。")
                .define("prefetchShadowDoor", true);
        THUNDERCLOUD_RETALIATION = builder.comment("普通雷云和高压雷云有效受伤后反击。关闭时仍保留雷击免疫和连锁反击修复。")
                .define("thundercloudRetaliation", true);
        RESTORE_MELTDREAM_CHEST_LOOT = builder.comment("恢复 beta0.4.2 中融梦宝箱二阶/三阶震动对应的稀有战利品结算，解决开箱始终只出基础低级物品的问题。")
                .define("restoreMeltdreamChestLoot", true);
        SPEC = builder.build();
    }

    public static boolean worldStructuresOnce() {
        return !SPEC.isLoaded() || WORLD_STRUCTURES_ONCE.get();
    }

    public static boolean prefetchShadowDoor() {
        return !SPEC.isLoaded() || PREFETCH_SHADOW_DOOR.get();
    }

    public static boolean thundercloudRetaliation() {
        return !SPEC.isLoaded() || THUNDERCLOUD_RETALIATION.get();
    }

    public static boolean restoreMeltdreamChestLoot() {
        return !SPEC.isLoaded() || RESTORE_MELTDREAM_CHEST_LOOT.get();
    }

    public Pasterdreambugfix(FMLJavaModLoadingContext context) {
        var original = ModList.get().getModFileById("pasterdream").getFile();
        if (!java.nio.file.Files.isRegularFile(original.findResource("net/pasterdream/item/BlueprintItem.class"))
                || !java.nio.file.Files.isRegularFile(original.findResource("net/pasterdream/world/SanHelper.class"))) {
            if (java.nio.file.Files.isRegularFile(original.findResource("net/pasterdream/procedures/Blueprint0Pr0Procedure.class"))
                    && java.nio.file.Files.isRegularFile(original.findResource("net/pasterdream/procedures/Blueprint1Pr0Procedure.class"))
                    && java.nio.file.Files.isRegularFile(original.findResource("net/pasterdream/world/inventory/BlueprintGui0Menu.class"))) {
                MinecraftForge.EVENT_BUS.addListener(WindJourneyHints::tick);
                context.registerConfig(ModConfig.Type.COMMON, SPEC);
                LOGGER.info("Legacy PasterDream detected. Blueprint menu, Wind Journey and desert village fixes enabled.");
            } else {
                LOGGER.error("Unsupported PasterDream archive. Install Forge beta0.4.2 (file 7461701). Fixes disabled.");
            }
            return;
        }
        context.registerConfig(ModConfig.Type.COMMON, SPEC);
        context.getModEventBus().addListener(this::setup);
        context.getModEventBus().addListener(this::addPack);
        MinecraftForge.EVENT_BUS.addListener(this::stopped);
        MinecraftForge.EVENT_BUS.addListener(WindJourneyHints::tick);
        MinecraftForge.EVENT_BUS.addListener(this::strip);
        MinecraftForge.EVENT_BUS.addListener(PasterText::tooltip);
        MinecraftForge.EVENT_BUS.addListener(TemporaryMode::clonePlayer);
        MinecraftForge.EVENT_BUS.addListener(StoryProgress::copyLegacyGift);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> StoryProgress.resume(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> StoryProgress.resume(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> TemporaryMode.reconcile(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> TemporaryMode.reconcile(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> TemporaryMode.reconcile(event));
    }

    private void strip(BlockEvent.BlockToolModificationEvent event) {
        if (event.getToolAction() != ToolActions.AXE_STRIP || event.getFinalState() != event.getState()
                || !event.getHeldItemStack().canPerformAction(ToolActions.AXE_STRIP)) return;
        Block source = event.getState().getBlock();
        Block result;
        if (source == PasterdreamModBlocks.SHADOW_STEM.get()) result = PasterdreamModBlocks.STRIPPED_SHADOW_STEM.get();
        else if (source == PasterdreamModBlocks.SHADOW_HYPHAE.get()) result = PasterdreamModBlocks.STRIPPED_SHADOW_HYPHAE.get();
        else if (source == PasterdreamModBlocks.WINDMOOR_LOG.get()) result = PasterdreamModBlocks.STRIPPED_WINDMOOR_LOG.get();
        else if (source == PasterdreamModBlocks.WINDMOOR_WOOD.get()) result = PasterdreamModBlocks.STRIPPED_WINDMOOR_WOOD.get();
        else return;
        event.setFinalState(result.withPropertiesOf(event.getState()));
    }

    private void stopped(ServerStoppedEvent event) {
        WORK.clear();
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DeferredRules.register();
            int cap = TRACKING.get();
            int adjusted = 0;
            int colored = 0;
            if (cap > 0) {
                for (var entry : PasterdreamModEntities.REGISTRY.getEntries()) {
                    var type = entry.get();
                    if (type.clientTrackingRange() > cap) {
                        TrackingAccess access = (TrackingAccess) (Object) type;
                        access.pd$setRange(cap);
                        access.pd$setSupplier(ignored -> cap);
                        adjusted++;
                    }
                }
            }
            if (MAP_COLORS.get()) {
                for (var entry : PasterdreamModBlocks.REGISTRY.getEntries()) {
                    MapColor color = BlockColors.lookup(entry.getId().getPath());
                    if (color == MapColor.NONE) continue;
                    for (var state : entry.get().getStateDefinition().getPossibleStates()) {
                        StateColorAccess access = (StateColorAccess) (Object) state;
                        if (access.pd$getColor() == MapColor.NONE) {
                            access.pd$setColor(color);
                            colored++;
                        }
                    }
                }
            }
            LOGGER.info("Adjusted tracking for {} entity types and assigned colors to {} block states", adjusted, colored);
        });
    }

    private void addPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        var path = ModList.get().getModContainerById(MOD_ID).orElseThrow().getModInfo()
                .getOwningFile().getFile().findResource("resourcepacks/pasterdream_fixes");
        var pack = Pack.readMetaAndCreate(MOD_ID + ":overrides", Component.literal("PasterDream Bug Fixes"),
                true, id -> new PathPackResources(id, path, true), PackType.CLIENT_RESOURCES,
                Pack.Position.TOP, PackSource.BUILT_IN);
        if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack));
    }
}
