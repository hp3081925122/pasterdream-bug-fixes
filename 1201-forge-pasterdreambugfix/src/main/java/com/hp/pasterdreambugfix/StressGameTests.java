package com.hp.pasterdreambugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.pasterdream.init.PasterdreamModEntities;
import net.pasterdream.procedures.CalleCard6Pr0Procedure;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.init.PasterdreamModFluids;
import net.pasterdream.procedures.DreamCauldronRecipePr0Procedure;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.pasterdream.block.entity.DreamAccumulatorTileEntity;
import net.pasterdream.block.entity.DreamSpawner0BlockEntity;
import net.pasterdream.block.entity.ShadowBlastFurnaceTileEntity;
import net.pasterdream.capability.MeltDreamEnergyCapability;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.DreamSpawner0Pr0Procedure;
import net.pasterdream.procedures.DreamSpawner0Pr2Procedure;

@GameTestHolder(Pasterdreambugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StressGameTests {
    @GameTest(template = "empty")
    public static void energyBoundary(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var cap = player.getCapability(MeltDreamEnergyCapability.Provider.PLAYER_MELTDREAMENERGY_CAPABILITY)
                .orElseThrow(IllegalStateException::new);
        cap.setMeltDreamEnergy(2.5);
        test.assertTrue(MeltDreamEnergyCapability.consumePlayerMeltDreamEnergy(player, 2.5), "刚好付清被拒绝");
        test.assertFalse(MeltDreamEnergyCapability.consumePlayerMeltDreamEnergy(player, 2.6), "余额不足仍然成功");
        test.assertFalse(MeltDreamEnergyCapability.consumePlayerMeltDreamEnergy(player, -1), "允许负消耗");
        test.assertTrue(cap.getMeltDreamEnergy() == 2.5, "预测端重复扣费");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void shadowThresholds(GameTestHelper test) {
        var sword = new ItemStack(PasterdreamModItems.SHADOW_SWORD.get());
        var before = sword.copy();
        sword.getAttributeModifiers(EquipmentSlot.MAINHAND);
        test.assertTrue(ItemStack.matches(before, sword), "预览改变原始标签");
        sword.getOrCreateTag().putDouble("san", 0);
        var stats = sword.getAttributeModifiers(EquipmentSlot.MAINHAND);
        test.assertTrue(stats.get(Attributes.ATTACK_DAMAGE).stream().anyMatch(m -> m.getAmount() == 0.75)
                && stats.get(Attributes.ATTACK_SPEED).stream().anyMatch(m -> m.getAmount() == 0.5), "零理智加成丢失");
        var charm = (net.pasterdream.item.ShadowBreathItem) PasterdreamModItems.SHADOW_BREATH.get();
        var stack = new ItemStack(charm);
        for (int tier = 1; tier <= 3; tier++) {
            stack.getOrCreateTag().putInt("pasterdream.shadowbreath.level", tier);
            double expected = 1 << (tier - 1);
            var bonuses = charm.getAttributeModifiers(null, java.util.UUID.randomUUID(), stack);
            test.assertTrue(bonuses.get(Attributes.ATTACK_DAMAGE).stream().anyMatch(m -> m.getAmount() == expected), "饰品档位错误");
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void isolatedAttributes(GameTestHelper test) {
        var stack = new ItemStack(PasterdreamModItems.SHADOW_EROSION_SWORD.get());
        stack.getOrCreateTag().putDouble("paster_attack_damage_number", 0.5);
        stack.getOrCreateTag().putDouble("paster_attack_speed_number", 256);
        var main = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        test.assertTrue(main.get(Attributes.ATTACK_DAMAGE).stream().anyMatch(m -> m.getAmount() == 0.05), "小数伤害读取错误");
        test.assertTrue(main.get(Attributes.ATTACK_SPEED).stream().anyMatch(m -> m.getAmount() == 2.56), "攻速被截为字节");
        test.assertFalse(stack.getAttributeModifiers(EquipmentSlot.OFFHAND).get(Attributes.ATTACK_DAMAGE).stream()
                .anyMatch(m -> m.getAmount() == 0.05), "副手重复应用");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void spawnerInventory(GameTestHelper test) {
        var pos = test.absolutePos(new BlockPos(1, 1, 1));
        var level = test.getLevel();
        var player = test.makeMockSurvivalPlayer();
        level.setBlock(pos, PasterdreamModBlocks.DREAM_SPAWNER_0.get().defaultBlockState(), 3);
        var be = (DreamSpawner0BlockEntity) level.getBlockEntity(pos);
        var eggs = new ItemStack(Items.PIG_SPAWN_EGG, 16);
        player.setItemInHand(InteractionHand.MAIN_HAND, eggs);
        DreamSpawner0Pr2Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), player);
        test.assertTrue(be.isEmpty() && eggs.getCount() == 16, "样本变成可抽取物品");
        eggs.shrink(1);
        var saved = be.getUpdateTag();
        be.load(saved);
        test.assertTrue(ItemStack.of(be.getPersistentData().getCompound("pasterdreambugfix_egg")).getCount() == 1, "重载丢失独立样本");
        var stone = new ItemStack(Items.STONE);
        test.assertTrue(be.canPlaceItem(0, eggs) && !be.canPlaceItem(0, stone), "刷怪槽自动化限制失效");
        be.setItem(0, stone);
        DreamSpawner0Pr2Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), player);
        DreamSpawner0Pr0Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
        test.assertTrue(be.getItem(0).is(Items.STONE), "原有物品被覆盖");
        be.clearContent();
        level.setBlock(pos, PasterdreamModBlocks.DREAM_ACCUMULATOR.get().defaultBlockState(), 3);
        var machine = (DreamAccumulatorTileEntity) level.getBlockEntity(pos);
        var input = new ItemStack(PasterdreamModItems.SORBENT.get());
        test.assertTrue(machine.canPlaceItem(1, input) && !machine.canPlaceItem(0, input) && !machine.canPlaceItem(1, stone), "集梦器错槽输入");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void taggedBlasting(GameTestHelper test) {
        var pos = test.absolutePos(new BlockPos(1, 1, 1));
        var level = test.getLevel();
        var state = PasterdreamModBlocks.SHADOW_BLAST_FURNACE.get().defaultBlockState();
        level.setBlock(pos, state, 3);
        var be = (ShadowBlastFurnaceTileEntity) level.getBlockEntity(pos);
        var data = be.getUpdateTag();
        data.putString("workingRecipe", "pasterdream:shadow_blasting/shadow_blasting_blackmetal_grain");
        data.putInt("blastingTime", 99);
        be.load(data);
        var output = new ItemStack(PasterdreamModItems.BLACKMETAL_GRAIN.get());
        output.getOrCreateTag().putInt("variant", 1);
        be.setItem(2, output);
        ShadowBlastFurnaceTileEntity.blastingTick(level, pos, state, be);
        test.assertTrue(be.getWorkRecipeID() != null && output.getCount() == 1, "不同标签产物合并或配方丢失");
        be.setItem(2, ItemStack.EMPTY);
        ShadowBlastFurnaceTileEntity.blastingTick(level, pos, level.getBlockState(pos), be);
        test.assertTrue(be.getWorkRecipeID() == null && be.getItem(2).is(PasterdreamModItems.BLACKMETAL_GRAIN.get())
                && !be.getItem(2).hasTag(), "解除阻塞后产物错误");
        test.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void twoCooks(GameTestHelper test) {
        var level = test.getLevel();
        var first = test.makeMockSurvivalPlayer();
        var second = test.makeMockSurvivalPlayer();
        var pos = test.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(pos, PasterdreamModBlocks.DREAM_CAULDRON.get().defaultBlockState(), 3);
        var pot = (DreamCauldronTileEntity) level.getBlockEntity(pos);
        pot.setItem(0, new ItemStack(PasterdreamModItems.GUIDING_DRUG.get(), 2));
        pot.setItem(1, new ItemStack(Items.CORNFLOWER, 2));
        pot.setItem(2, new ItemStack(Items.REDSTONE, 2));
        pot.setItem(3, new ItemStack(PasterdreamModBlocks.DARK_CLOUD.get(), 2));
        var tank = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        tank.fill(new FluidStack(PasterdreamModFluids.MELTDREAM_LIQUID.get(), 200), IFluidHandler.FluidAction.EXECUTE);
        DreamCauldronRecipePr0Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), first);
        DreamCauldronRecipePr0Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), second);
        test.assertTrue(((CauldronBatch.Holder) pot).pd$batch() != null, "配方未进入等待状态");
        test.runAfterDelay(62, () -> {
            for (int i = 0; i < 4; i++) test.assertTrue(pot.getItem(i).getCount() == 1, "并发重复扣料");
            test.assertTrue(tank.getFluidInTank(0).getAmount() == 100, "扣液次数错误");
            test.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3),
                    item -> item.getItem().is(PasterdreamModItems.LIGHTNING_SPELL.get())).size() == 1, "成品数量错误");
            test.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void swappedIngredient(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(pos, PasterdreamModBlocks.DREAM_CAULDRON.get().defaultBlockState(), 3);
        var pot = (DreamCauldronTileEntity) level.getBlockEntity(pos);
        pot.setItem(0, new ItemStack(PasterdreamModItems.GUIDING_DRUG.get()));
        pot.setItem(1, new ItemStack(Items.CORNFLOWER));
        pot.setItem(2, new ItemStack(Items.REDSTONE));
        pot.setItem(3, new ItemStack(PasterdreamModBlocks.DARK_CLOUD.get()));
        var tank = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        tank.fill(new FluidStack(PasterdreamModFluids.MELTDREAM_LIQUID.get(), 100), IFluidHandler.FluidAction.EXECUTE);
        DreamCauldronRecipePr0Procedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), test.makeMockSurvivalPlayer());
        pot.setItem(2, new ItemStack(Items.DIAMOND));
        test.runAfterDelay(62, () -> {
            test.assertTrue(tank.getFluidInTank(0).getAmount() == 100 && pot.getItem(2).is(Items.DIAMOND)
                    && !pot.getItem(0).isEmpty() && ((CauldronBatch.Holder) pot).pd$batch() == null, "换料后仍结算或未解锁");
            test.succeed();
        });
    }
    @GameTest(template = "empty")
    public static void overlappingCards(GameTestHelper test) {
        var target = test.spawnWithNoFreeWill(EntityType.ZOMBIE_VILLAGER, 1, 1, 1);
        var removed = test.spawnWithNoFreeWill(EntityType.ZOMBIE_VILLAGER, 2, 1, 1);
        var pos = target.blockPosition();
        var player = test.makeMockSurvivalPlayer();
        for (int i = 0; i < 2; i++) {
            CalleCard6Pr0Procedure.execute(test.getLevel(), target.getX(), target.getY(), target.getZ(),
                    player, new ItemStack(PasterdreamModItems.CALLE_CARD_6.get()));
        }
        removed.discard();
        test.runAfterDelay(5, () -> {
            test.assertTrue(target.isRemoved(), "原僵尸村民未转化");
            test.assertTrue(test.getLevel().getEntitiesOfClass(Villager.class, new AABB(pos).inflate(4)).size() == 1,
                    "两张卡牌重复转化或已移除的村民被复活");
            test.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void singleUseInteractions(GameTestHelper test) {
        var fox = test.spawnWithNoFreeWill(PasterdreamModEntities.GOLDEN_FOX.get(), 1, 1, 1);
        var crystal = test.spawnWithNoFreeWill(PasterdreamModEntities.MELTDREAM_CRYSTAL_ENTITY.get(), 2, 1, 1);
        var area = new AABB(fox.blockPosition()).inflate(4);
        var player = test.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE, 2));
        for (int i = 0; i < 2; i++) {
            fox.mobInteract(player, InteractionHand.MAIN_HAND);
            crystal.mobInteract(player, InteractionHand.OFF_HAND);
        }
        test.assertTrue(player.getMainHandItem().getCount() == 1, "已消失的狐狸再次扣费");
        test.runAfterDelay(17, () -> {
            for (var item : java.util.List.of(Items.ENCHANTED_GOLDEN_APPLE, PasterdreamModItems.MELTDREAM_CRYSTAL_0.get())) {
                int count = test.getLevel().getEntitiesOfClass(ItemEntity.class, area, e -> e.getItem().is(item)).stream()
                        .mapToInt(e -> e.getItem().getCount()).sum();
                test.assertTrue(count == 1, "重复交互的产物数量错误 " + item + " " + count);
            }
            test.succeed();
        });
    }
}
