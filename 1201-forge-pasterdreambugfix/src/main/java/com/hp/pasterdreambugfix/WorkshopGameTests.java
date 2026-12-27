package com.hp.pasterdreambugfix;

import java.lang.reflect.Proxy;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.pasterdream.block.entity.WorkshopAnvilBlockEntity;
import net.pasterdream.block.entity.WorkshopBlastBlockEntity;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModGameRules;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.GenerateWorldPr0Procedure;
import net.pasterdream.procedures.WorkshopAnvilPr0Procedure;
import net.pasterdream.procedures.WorkshopAnvilPr1Procedure;
import net.pasterdream.procedures.WorkshopBlastPr1Procedure;
import net.pasterdream.procedures.WorkshopCauldeonPr0Procedure;
import net.pasterdream.procedures.WorkshopGrindPr0Procedure;

@GameTestHolder(Pasterdreambugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopGameTests {
    @GameTest(template = "empty")
    public static void previewWorld(GameTestHelper test) {
        var preview = (LevelAccessor) Proxy.newProxyInstance(LevelAccessor.class.getClassLoader(),
                new Class<?>[]{LevelAccessor.class}, (proxy, method, args) -> {
                    throw new IllegalStateException("预览世界被访问 " + method.getName());
                });
        GenerateWorldPr0Procedure.execute(preview);
        var rules = test.getLevel().getGameRules();
        rules.getInt(PasterdreamModGameRules.RANDOMCOORDX);
        rules.getInt(PasterdreamModGameRules.RANDOMCOORDZ);
        rules.getInt(PasterdreamModGameRules.PASTERDREAM_WIND_DIRECTION);
        rules.getInt(PasterdreamModGameRules.STARTSANONREVIVE);
        rules.getInt(PasterdreamModGameRules.SANVARIABILITYPERTICK);
        rules.getBoolean(PasterdreamModGameRules.SANCHECKSYSTEM);
        rules.getBoolean(PasterdreamModGameRules.PASTERDREAMDEBUGMODE);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void simultaneousWorkpieces(GameTestHelper test) {
        var level = test.getLevel();
        var a = new BlockPos(1, 1, 1);
        var b = new BlockPos(2, 1, 1);
        test.setBlock(a, PasterdreamModBlocks.WORKSHOP_BLAST.get());
        test.setBlock(b, PasterdreamModBlocks.WORKSHOP_ANVIL.get());
        var furnace = (WorkshopBlastBlockEntity) test.getBlockEntity(a);
        var anvil = (WorkshopAnvilBlockEntity) test.getBlockEntity(b);
        var f = furnace.getBlockPos();
        var p = anvil.getBlockPos();
        var sword = new ItemStack(PasterdreamModItems.SHADOW_SWORD_EMBRYO.get());
        sword.getOrCreateTag().putDouble("process", 1);
        sword.getOrCreateTag().putDouble("paster_attack_damage_number", 4);
        anvil.setItem(0, sword);
        WorkshopAnvilPr0Procedure.execute(level, p.getX(), p.getY(), p.getZ());
        anvil.getPersistentData().putDouble("score", 15);
        var wand = new ItemStack(PasterdreamModItems.DREAM_WAND_EMBRYO.get());
        wand.getOrCreateTag().putString("owner", "A");
        furnace.setItem(0, wand);
        furnace.setItem(2, new ItemStack(Items.LAVA_BUCKET));
        WorkshopBlastPr1Procedure.execute(level, f.getX(), f.getY(), f.getZ());
        test.assertTrue(anvil.getItem(0).isEmpty() && furnace.getItem(0).isEmpty(), "两台机器未能同时开工");
        var saved = furnace.getUpdateTag();
        test.assertTrue(saved.contains(WorkshopJob.KEY), "未保存锻炉原胚");
        ((WorkshopJob) furnace).pd$workpiece(ItemStack.EMPTY);
        furnace.load(saved);
        anvil.load(anvil.getUpdateTag());
        for (int i = 0; i < 16; i++) WorkshopAnvilPr1Procedure.execute(level, p.getX(), p.getY(), p.getZ());
        var output = anvil.getItem(1);
        test.assertTrue(output.is(sword.getItem()) && output.getOrCreateTag().getDouble("process") == 2
                && output.getOrCreateTag().getDouble("paster_attack_damage_number") == 6, "锻造分数或原胚被覆盖");
        for (int i = 0; i < 22; i++) WorkshopBlastPr1Procedure.execute(level, f.getX(), f.getY(), f.getZ());
        test.assertTrue(furnace.getItem(4).isEmpty(), "锻炉提前出料");
        furnace.setItem(4, new ItemStack(Items.DIAMOND));
        WorkshopBlastPr1Procedure.execute(level, f.getX(), f.getY(), f.getZ());
        test.assertTrue(furnace.getItem(4).is(Items.DIAMOND), "覆盖了已有物品");
        furnace.setItem(4, ItemStack.EMPTY);
        WorkshopBlastPr1Procedure.execute(level, f.getX(), f.getY(), f.getZ());
        var result = furnace.getItem(4);
        test.assertTrue(result.is(wand.getItem()) && result.getOrCreateTag().getDouble("process") == 1
                && "A".equals(result.getOrCreateTag().getString("owner")), "重载后原胚或标签丢失");
        test.assertFalse(furnace.getUpdateTag().contains(WorkshopJob.KEY) || anvil.getUpdateTag().contains(WorkshopJob.KEY), "结算后仍保存原胚");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void fuelAndRemoval(GameTestHelper test) {
        var level = test.getLevel();
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.WORKSHOP_BLAST.get());
        var be = (WorkshopBlastBlockEntity) test.getBlockEntity(BlockPos.ZERO);
        var p = be.getBlockPos();
        be.getPersistentData().putBoolean("switch", true);
        WorkshopBlastPr1Procedure.execute(level, p.getX(), p.getY(), p.getZ());
        test.assertFalse(be.getPersistentData().getBoolean("switch"), "旧存档丢失原胚后未解除占用");
        var input = new ItemStack(PasterdreamModItems.DREAM_WAND_EMBRYO.get());
        input.getOrCreateTag().putDouble("process", 2);
        be.setItem(0, input);
        be.setItem(2, new ItemStack(Items.LAVA_BUCKET));
        var tank = be.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        var named = new ItemStack(Items.BUCKET);
        named.getOrCreateTag().putString("name", "kept");
        for (var stack : List.of(named, new ItemStack(Items.BUCKET, 16), new ItemStack(Items.APPLE))) {
            be.setItem(3, stack);
            WorkshopBlastPr1Procedure.execute(level, p.getX(), p.getY(), p.getZ());
            test.assertTrue(be.getItem(2).is(Items.LAVA_BUCKET) && be.getItem(3) == stack
                    && tank.getFluidInTank(0).getAmount() == 0, "退桶位被覆盖");
        }
        be.setItem(3, ItemStack.EMPTY);
        WorkshopBlastPr1Procedure.execute(level, p.getX(), p.getY(), p.getZ());
        test.assertTrue(be.getItem(0) == input && tank.getFluidInTank(0).getAmount() == 1000, "已淬火物品被重复煅烧");
        input.getOrCreateTag().putDouble("process", 0);
        WorkshopBlastPr1Procedure.execute(level, p.getX(), p.getY(), p.getZ());
        test.assertTrue(be.getItem(0).isEmpty() && be.getItem(3).getCount() == 1 && tank.getFluidInTank(0).getAmount() == 0, "投料或退桶失败");
        test.setBlock(BlockPos.ZERO, Blocks.AIR);
        test.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(1),
                e -> e.getItem().is(PasterdreamModItems.DREAM_WAND_EMBRYO.get())).size() == 1, "拆除未返还唯一原胚");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void handFinishing(GameTestHelper test) {
        var level = test.getLevel();
        var p = test.absolutePos(BlockPos.ZERO);
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.WORKSHOP_CAULDEON.get());
        var player = test.makeMockSurvivalPlayer();
        var input = new ItemStack(PasterdreamModItems.DREAM_WAND_EMBRYO.get());
        input.getOrCreateTag().putDouble("process", 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, input);
        WorkshopCauldeonPr0Procedure.execute(level, p.getX(), p.getY(), p.getZ(), player);
        var dropped = level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(2), e -> e.getItem().is(input.getItem()));
        test.assertTrue(dropped.size() == 1 && player.getMainHandItem().isEmpty(), "淬火结算次数错误");
        player.setItemInHand(InteractionHand.MAIN_HAND, dropped.get(0).getItem().copy());
        dropped.get(0).discard();
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.WORKSHOP_GRIND.get());
        player.giveExperienceLevels(10);
        for (int i = 0; i < 9; i++) WorkshopGrindPr0Procedure.execute(level, p.getX(), p.getY(), p.getZ(), player);
        test.assertTrue(player.experienceLevel == 1, "九次打磨扣费错误");
        player.giveExperienceLevels(-1);
        WorkshopGrindPr0Procedure.execute(level, p.getX(), p.getY(), p.getZ(), player);
        test.assertTrue(player.getMainHandItem().is(input.getItem()), "经验不足仍能出成品");
        player.giveExperienceLevels(1);
        WorkshopGrindPr0Procedure.execute(level, p.getX(), p.getY(), p.getZ(), player);
        test.assertTrue(player.experienceLevel == 0 && player.getMainHandItem().is(PasterdreamModItems.DREAM_WAND.get()), "最后一级未扣或成品错误");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void workshopSlots(GameTestHelper test) {
        for (var block : List.of(PasterdreamModBlocks.WORKSHOP_BLAST, PasterdreamModBlocks.WORKSHOP_ANVIL,
                PasterdreamModBlocks.WEAPON_WORKSHOP, PasterdreamModBlocks.WORKSHOP_CAULDEON, PasterdreamModBlocks.WORKSHOP_GRIND)) {
            test.setBlock(BlockPos.ZERO, block.get());
            var box = (Container) test.getBlockEntity(BlockPos.ZERO);
            int inputs = block == PasterdreamModBlocks.WORKSHOP_BLAST ? 3 : block == PasterdreamModBlocks.WORKSHOP_ANVIL ? 1
                    : block == PasterdreamModBlocks.WEAPON_WORKSHOP ? 6 : 0;
            for (int i = 0; i < box.getContainerSize(); i++) {
                test.assertTrue(box.canPlaceItem(i, new ItemStack(Items.LAVA_BUCKET)) == (i < inputs), "自动化槽位错误 " + block.getId() + " " + i);
            }
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void fluidLifetime(GameTestHelper test) {
        for (var block : List.of(PasterdreamModBlocks.WORKSHOP_BLAST, PasterdreamModBlocks.DREAM_CAULDRON,
                PasterdreamModBlocks.SHADOW_BLAST_FURNACE)) {
            test.setBlock(BlockPos.ZERO, block.get());
            var be = test.getBlockEntity(BlockPos.ZERO);
            var cap = be.getCapability(ForgeCapabilities.FLUID_HANDLER);
            test.assertTrue(cap.isPresent() && cap == be.getCapability(ForgeCapabilities.FLUID_HANDLER), "重复创建流体能力 " + block.getId());
            test.setBlock(BlockPos.ZERO, Blocks.AIR);
            test.assertFalse(cap.isPresent(), "旧流体能力仍可访问 " + block.getId());
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void bagSync(GameTestHelper test) {
        for (var bag : List.of(PasterdreamModItems.STORAGE_BAG, PasterdreamModItems.STORAGE_BAG_0)) {
            var source = new ItemStack(bag.get());
            var target = new ItemStack(bag.get());
            var from = source.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            var to = target.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            from.insertItem(0, new ItemStack(Items.APPLE), false);
            target.readShareTag(source.getShareTag());
            test.assertTrue(source.getTag() == null && target.getTag() == null && to.getStackInSlot(0).is(Items.APPLE), "同步污染物品或物品未到达");
            from.extractItem(0, 1, false);
            target.readShareTag(source.getShareTag());
            test.assertTrue(to.getStackInSlot(0).isEmpty(), "重复同步残留旧物品");
        }
        test.succeed();
    }
}
