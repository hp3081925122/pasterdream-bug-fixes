package com.hp.pasterdreambugfix;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.pasterdream.init.PasterdreamModMobEffects;
import net.pasterdream.procedures.HealthboostArmorPr0Procedure;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.init.ItemAnimationFactory;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModAttributes;
import net.pasterdream.procedures.DreamAccumulatorGuiPr0Procedure;
import net.pasterdream.procedures.ShadowDungeonPortalPr1Procedure;
import net.pasterdream.procedures.WeaponWorkshopGuiPr0Procedure;
import net.pasterdream.init.PasterdreamModEntities;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.network.BlueprintGui0ButtonMessage;
import net.pasterdream.network.TheEndlessBookOfDreamSeekersGuiSlotMessage;
import net.pasterdream.procedures.DeepTreasureIfProcedure;
import net.pasterdream.world.inventory.BlueprintGui0Menu;
import net.pasterdream.world.inventory.StorageBagGuiMenu;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(Pasterdreambugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PasterGameTests {
    @GameTest(template = "empty")
    public static void audit(GameTestHelper test) {
        MixinEnvironment.getCurrentEnvironment().audit();
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void delayedWork(GameTestHelper test) {
        List<Integer> order = new ArrayList<>();
        PasterdreamMod.queueServerWork(0, () -> {
            order.add(1);
            PasterdreamMod.queueServerWork(1, () -> order.add(4));
        });
        PasterdreamMod.queueServerWork(-1, () -> order.add(2));
        PasterdreamMod.queueServerWork(2, () -> order.add(3));
        test.runAfterDelay(4, () -> {
            test.assertTrue(order.equals(List.of(1, 2, 3, 4)), "延迟顺序错误 " + order);
            test.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void registries(GameTestHelper test) {
        int count = 0;
        for (var entry : PasterdreamModBlocks.REGISTRY.getEntries()) {
            var color = BlockColors.lookup(entry.getId().getPath());
            if (color == MapColor.NONE) continue;
            for (var state : entry.get().getStateDefinition().getPossibleStates()) {
                test.assertTrue(state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) != MapColor.NONE,
                        "缺少地图色 " + entry.getId());
            }
            count++;
        }
        test.assertTrue(count == 271, "地图色清单不全");
        test.assertTrue(PasterdreamModBlocks.DREAM_TRAIN_STRUCTURE.get().defaultBlockState()
                .getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) == MapColor.NONE, "占位方块应透明");
        test.assertTrue(PasterdreamModBlocks.DYEDREAM_LOG.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_AXE), "斧标签");
        test.assertTrue(PasterdreamModBlocks.DYEDREAM_DIRT.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_SHOVEL), "锹标签");
        test.assertTrue(PasterdreamModBlocks.DYEDREAM_LEAVES.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_HOE), "锄标签");
        for (var entry : PasterdreamModEntities.REGISTRY.getEntries()) {
            test.assertTrue(entry.get().clientTrackingRange() == 10, "追踪距离错误 " + entry.getId());
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void readOnlyTags(GameTestHelper test) {
        var player = test.makeMockPlayer();
        var stone = new ItemStack(Items.STONE);
        player.setItemInHand(InteractionHand.OFF_HAND, stone);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(PasterdreamModItems.DREAM_METER.get()));
        ItemAnimationFactory.animatedItems(new TickEvent.PlayerTickEvent(TickEvent.Phase.START, player));
        test.assertFalse(DeepTreasureIfProcedure.execute(stone), "空标签被判为宝物");
        test.assertFalse(stone.hasTag(), "普通副手物品产生空标签");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void offhandBag(GameTestHelper test) {
        var player = test.makeMockPlayer();
        var bag = new ItemStack(PasterdreamModItems.STORAGE_BAG.get());
        player.setItemInHand(InteractionHand.OFF_HAND, bag);
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            data.writeBlockPos(player.blockPosition());
            data.writeByte(1);
            var menu = new StorageBagGuiMenu(1, player.getInventory(), data);
            player.containerMenu = menu;
            StorageBagGuiMenu.onPlayerTick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
            test.assertTrue(player.containerMenu == menu && menu.stillValid(player), "副手储物袋误关闭");
            var handler = bag.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            test.assertFalse(handler.isItemValid(0, new ItemStack(PasterdreamModItems.STORAGE_BAG_0.get())), "允许跨尺寸套袋");
            test.assertTrue(handler.isItemValid(0, new ItemStack(Items.APPLE)), "普通物品被拒绝");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            test.assertFalse(menu.stillValid(player), "换手后旧菜单仍有效");
        } finally {
            data.release();
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void blueprint(GameTestHelper test) {
        var player = test.makeMockPlayer();
        var pos = player.blockPosition();
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            data.writeResourceLocation(ResourceLocation.fromNamespaceAndPath("pasterdream", "weapon_workshop"));
            data.writeBlockPos(pos);
            data.writeBoolean(true);
            var menu = new BlueprintGui0Menu(1, player.getInventory(), data);
            player.containerMenu = menu;
            test.assertTrue(((BlueprintPages) menu).pd$pageCount() == 4, "图纸页数错误");
            test.assertTrue(menu.getSlot(5).getItem().is(Items.STONE_BRICKS), "第一页内容缺失");
            BlueprintGui0ButtonMessage.handleButtonAction(player, 0, pos.getX(), pos.getY(), pos.getZ());
            BlueprintGui0ButtonMessage.handleButtonAction(player, 99, pos.getX(), pos.getY(), pos.getZ());
            BlueprintGui0ButtonMessage.handleButtonAction(player, 2, pos.getX() + 1, pos.getY(), pos.getZ());
            test.assertTrue(menu.getSlot(5).getItem().is(Items.STONE_BRICKS), "非法翻页改变了内容");
            BlueprintGui0ButtonMessage.handleButtonAction(player, 2, pos.getX(), pos.getY(), pos.getZ());
            var page = menu.getBluePrint().get(1);
            for (int i = 0; i < 25; i++) {
                test.assertTrue(menu.getSlot(i).getItem().getItem() == page.get(i), "第二页槽位错误 " + i);
            }
        } finally {
            data.release();
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void wrongMenu(GameTestHelper test) {
        var player = test.makeMockPlayer();
        test.setBlock(BlockPos.ZERO, Blocks.STONE);
        var pos = test.absolutePos(BlockPos.ZERO);
        var before = test.getLevel().getBlockState(pos);
        TheEndlessBookOfDreamSeekersGuiSlotMessage.handleSlotAction(player, 0, 0, 0, pos.getX(), pos.getY(), pos.getZ());
        test.assertTrue(test.getLevel().getBlockState(pos) == before, "不匹配的界面操作改变了方块");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void itemData(GameTestHelper test) {
        var tool = new ItemStack(PasterdreamModItems.PLIERS.get());
        tool.getOrCreateTag().putString("sample", "kept");
        var used = tool.getCraftingRemainingItem();
        test.assertTrue(used.getDamageValue() == 1 && tool.getDamageValue() == 0, "工具耐久结算错误");
        test.assertTrue("kept".equals(used.getOrCreateTag().getString("sample")), "钳子标签丢失");
        tool.getOrCreateTag().putBoolean("Unbreakable", true);
        test.assertTrue(tool.getCraftingRemainingItem().getDamageValue() == 0, "不可破坏工具被扣耐久");
        var notes = new ItemStack(PasterdreamModItems.DREAMNOTES_0.get());
        notes.getOrCreateTag().putString("sample", "kept");
        notes.getItem().readShareTag(notes, notes.getTag());
        test.assertTrue("kept".equals(notes.getCraftingRemainingItem().getOrCreateTag().getString("sample")), "笔记标签丢失");
        var spell = new ItemStack(PasterdreamModItems.FURY_SPELL.get());
        test.assertTrue(spell.getDestroySpeed(net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()) == 1.0F, "手持法术无法挖掘");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void optionalTags(GameTestHelper test) {
        var heart = new ItemStack(PasterdreamModItems.SCULK_HEART.get());
        test.assertTrue(heart.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "sculk_heart"))),
                "缺少联动模组时本体物品标签丢失");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void lootContainers(GameTestHelper test) {
        for (var type : List.of(PasterdreamModBlocks.SHADOW_CHEST, PasterdreamModBlocks.WINDMOOR_CRATE,
                PasterdreamModBlocks.PICNIC_BASKET)) {
            test.setBlock(BlockPos.ZERO, type.get());
            var box = (RandomizableContainerBlockEntity) test.getBlockEntity(BlockPos.ZERO);
            box.setLootTable(ResourceLocation.fromNamespaceAndPath("minecraft", "chests/simple_dungeon"), 1L);
            test.assertTrue(box.saveWithoutMetadata().contains("LootTable"), "未写入战利品表");
            test.assertFalse(box.isEmpty(), "待生成战利品的容器被判空 " + type.getId());
            test.assertFalse(box.saveWithoutMetadata().contains("LootTable"), "未结算战利品表");
            box.clearContent();
            test.assertTrue(box.isEmpty(), "清空后重复生成战利品");
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void armorBoost(GameTestHelper test) {
        var player = test.makeMockPlayer();
        var armor = PasterdreamModMobEffects.DYEDREAM_ARMOR_BUFF.get();
        player.addEffect(new MobEffectInstance(armor, 100));
        HealthboostArmorPr0Procedure.execute(player);
        test.assertFalse(player.hasEffect(MobEffects.HEALTH_BOOST), "遍历中立即添加生命提升");
        test.runAfterDelay(2, () -> {
            test.assertTrue(player.hasEffect(MobEffects.HEALTH_BOOST), "套装未补生命提升");
            player.removeAllEffects();
            test.assertTrue(player.getActiveEffects().isEmpty(), "清除后残留套装效果");
            player.addEffect(new MobEffectInstance(armor, 100));
            HealthboostArmorPr0Procedure.execute(player);
            player.removeAllEffects();
            test.runAfterDelay(2, () -> {
                test.assertTrue(player.getActiveEffects().isEmpty(), "套装已清除仍追加生命提升");
                test.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void lostChargeTarget(GameTestHelper test) {
        int checked = 0;
        for (var type : List.of(PasterdreamModEntities.AARONCOS_LEFTHAND_0, PasterdreamModEntities.SHADOW_GHOST,
                PasterdreamModEntities.SHADOW_HAND, PasterdreamModEntities.SHADOW_SQUEAL_GHOST_0,
                PasterdreamModEntities.SHADOW_SQUEAL_GHOST)) {
            var mob = type.get().create(test.getLevel());
            test.assertTrue(mob != null, "冲锋实体创建失败");
            for (var wrapped : mob.goalSelector.getAvailableGoals()) {
                var goal = wrapped.getGoal();
                if (goal.getClass().getSuperclass() != net.minecraft.world.entity.ai.goal.Goal.class
                        || !goal.getClass().isAnonymousClass()) continue;
                goal.start();
                goal.tick();
                checked++;
            }
        }
        test.assertTrue(checked == 5, "未测试全部冲锋目标 " + checked);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void shearsDrops(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var pos = test.absolutePos(BlockPos.ZERO);
        var tool = new ItemStack(Items.SHEARS);
        int checked = 0;
        for (var entry : PasterdreamModBlocks.REGISTRY.getEntries()) {
            var state = entry.get().defaultBlockState();
            if (!state.is(net.pasterdream.event.BlocksEvent.BLOCK_CAN_SHEARS)) continue;
            var drops = Block.getDrops(state, test.getLevel(), pos, null, player, tool);
            int count = drops.stream().filter(stack -> stack.is(entry.get().asItem())).mapToInt(ItemStack::getCount).sum();
            test.assertTrue(count == 1, "剪刀掉落数量异常 " + entry.getId() + " " + count);
            checked++;
        }
        test.assertTrue(checked == 15, "剪刀标签数量异常 " + checked);
        var grass = PasterdreamModBlocks.GRASS_3.get().defaultBlockState();
        test.assertFalse(Block.getDrops(grass, test.getLevel(), pos, null, player, ItemStack.EMPTY)
                .stream().anyMatch(stack -> !stack.isEmpty()), "空手产生了剪刀掉落");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void effectBonuses(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var luck = player.getAttribute(PasterdreamModAttributes.LUCK.get());
        var wish = PasterdreamModMobEffects.MEMENTO_BUFF.get();
        var snow = PasterdreamModMobEffects.SNOW_VOW_BUFF.get();
        luck.setBaseValue(4);
        player.addEffect(new MobEffectInstance(wish, 80));
        player.addEffect(new MobEffectInstance(wish, 160));
        player.addEffect(new MobEffectInstance(snow, 100));
        test.assertTrue(luck.getBaseValue() == 4 && luck.getValue() == 17, "刷新时祈愿叠加或覆盖基础值");
        test.assertTrue(EffectAttributes.skillBase(luck) == 17, "钓鱼没有计入效果");
        luck.setBaseValue(8);
        player.removeEffect(wish);
        test.assertTrue(luck.getValue() == 11, "祈愿移除后影响其他加成");
        player.removeEffect(snow);
        test.assertTrue(luck.getValue() == 8 && luck.getBaseValue() == 8, "效果结束时覆盖了外部基础值");
        var ghost = PasterdreamModEntities.SHADOW_GHOST.get().create(test.getLevel());
        ghost.addEffect(new MobEffectInstance(wish, 10));
        ghost.removeEffect(wish);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void noteIdentity(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var note = new ItemStack(PasterdreamModItems.DREAMNOTES_7.get());
        note.getOrCreateTag().putBoolean("custom", true);
        player.setItemInHand(InteractionHand.OFF_HAND, note);
        DreamAccumulatorGuiPr0Procedure.execute(player);
        test.assertTrue(player.getMainHandItem().isEmpty() && player.getOffhandItem() == note, "已有改名笔记时又发了一本");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void workshop(GameTestHelper test) {
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.WEAPON_WORKSHOP.get());
        var box = (RandomizableContainerBlockEntity) test.getBlockEntity(BlockPos.ZERO);
        var pos = test.absolutePos(BlockPos.ZERO);
        var ingredients = List.of(PasterdreamModItems.MELTDREAM_CRYSTAL_0, PasterdreamModItems.TITANIUM_INGOT,
                PasterdreamModItems.BLACKSTICK, PasterdreamModItems.DYEDREAM_DUST, PasterdreamModItems.DYEDREAMQUARTZ,
                PasterdreamModItems.ENHANCE_STONE_0);
        for (int i = 0; i < ingredients.size(); i++) box.setItem(i, new ItemStack(ingredients.get(i).get()));
        var player = test.makeMockSurvivalPlayer();
        WeaponWorkshopGuiPr0Procedure.execute(test.getLevel(), pos.getX(), pos.getY(), pos.getZ(), player);
        var result = box.getItem(6);
        test.assertTrue(result.is(PasterdreamModItems.DREAM_WAND_EMBRYO.get()), "工坊没有产出梦境法杖原胚");
        double bonus = result.getOrCreateTag().getDouble("paster_attack_damage_number");
        test.assertTrue(bonus >= 1 && bonus <= 5 && box.getItem(5).isEmpty(), "镶嵌没有与材料同步结算");
        box.clearContent();
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void dungeonCooldown(GameTestHelper test) {
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.SHADOW_DUNGEON_PORTAL.get());
        var data = test.getBlockEntity(BlockPos.ZERO).getPersistentData();
        var pos = test.absolutePos(BlockPos.ZERO);
        data.putBoolean("cd", true);
        data.putDouble("time", 1798);
        ShadowDungeonPortalPr1Procedure.execute(test.getLevel(), pos.getX(), pos.getY(), pos.getZ());
        test.assertTrue(data.getBoolean("cd") && data.getDouble("time") == 1799, "地牢冷却提前结束");
        ShadowDungeonPortalPr1Procedure.execute(test.getLevel(), pos.getX(), pos.getY(), pos.getZ());
        test.assertTrue(!data.getBoolean("cd") && data.getDouble("time") == 0, "地牢冷却没有结束");
        test.succeed();
    }
}
