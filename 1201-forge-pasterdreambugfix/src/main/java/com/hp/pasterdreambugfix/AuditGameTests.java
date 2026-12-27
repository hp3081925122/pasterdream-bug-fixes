package com.hp.pasterdreambugfix;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.pasterdream.event.PDEntityEvent;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModEntities;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.init.PasterdreamModMobEffects;
import net.pasterdream.procedures.LightMossPhantomMembranePr0Procedure;
import net.pasterdream.procedures.PaleBoneneedlePr0Procedure;

import java.util.List;

@GameTestHolder(Pasterdreambugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AuditGameTests {
    @GameTest(template = "empty")
    public static void lighting(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(BlockPos.ZERO);
        for (var block : List.of(PasterdreamModBlocks.THICK_CLOUD, PasterdreamModBlocks.SHADOW_BLAST_FURNACE)) {
            for (var state : block.get().getStateDefinition().getPossibleStates()) {
                test.assertTrue(state.getLightBlock(level, pos) == 15 && !state.propagatesSkylightDown(level, pos),
                        "实心方块漏光 " + state);
            }
        }
        for (var block : List.of(PasterdreamModBlocks.CHARGED_AMETHYST_BLOCK, PasterdreamModBlocks.PINKSLIME_BLOCK)) {
            var state = block.get().defaultBlockState();
            test.assertTrue(state.getLightBlock(level, pos) == 0 && state.propagatesSkylightDown(level, pos),
                    "透明材质完全遮光 " + state);
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void damageEffects(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var source = player.damageSources();
        var vulnerability = PasterdreamModMobEffects.VULNERABILITY_BUFF.get();
        for (int i = 0; i < 2; i++) {
            player.addEffect(new MobEffectInstance(vulnerability, 100, i));
            var event = new LivingDamageEvent(player, source.generic(), 10);
            PDEntityEvent.onEntityDamage(event);
            test.assertTrue(Math.abs(event.getAmount() - (11 + i)) < 0.001, "易伤倍率异常");
        }
        var evasion = PasterdreamModMobEffects.EVASION_BUFF.get();
        player.addEffect(new MobEffectInstance(evasion, 100));
        for (var damage : List.of(source.fellOutOfWorld(), source.genericKill())) {
            var event = new LivingDamageEvent(player, damage, 10);
            PDEntityEvent.onEntityDamage(event);
            test.assertTrue(!event.isCanceled() && event.getAmount() == 10 && player.hasEffect(evasion), "绕过无敌的伤害被改写");
        }
        var event = new LivingDamageEvent(player, source.generic(), 10);
        PDEntityEvent.onEntityDamage(event);
        test.assertTrue(event.isCanceled() && !player.hasEffect(evasion), "普通闪避失效");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void acceptedHit(GameTestHelper test) {
        var mob = PasterdreamModEntities.SHADOW_GOLEM.get().create(test.getLevel());
        var data = mob.getPersistentData();
        data.putDouble("time", 0);
        test.assertFalse(mob.hurt(mob.damageSources().cactus(), 2), "仙人掌免疫失效");
        test.assertTrue(data.getDouble("time") == 0, "免疫时推进了技能");
        test.assertTrue(mob.hurt(mob.damageSources().generic(), 2), "有效伤害未被接受");
        mob.hurt(mob.damageSources().generic(), 2);
        test.assertTrue(data.getDouble("time") == 10, "无敌帧重复触发或漏触发技能");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void privateSkills(GameTestHelper test) {
        var first = PasterdreamModEntities.BLACK_BEETLE_MOTHER.get().create(test.getLevel());
        var second = PasterdreamModEntities.BLACK_BEETLE_MOTHER.get().create(test.getLevel());
        var local = ((SkillState) first).pd$skills();
        test.assertTrue(local != ((SkillState) second).pd$skills(), "两只甲虫共享技能状态");
        var world = test.getLevel().getScoreboard();
        test.assertFalse(first.hurt(first.damageSources().fall(), 3), "母体摔落免疫失效");
        test.assertTrue(local.getObjective("skill") == null, "免疫时写入了召唤冷却");
        first.hurt(first.damageSources().generic(), 3);
        var skill = local.getObjective("skill");
        test.assertTrue(skill != null && local.getOrCreatePlayerScore(first.getScoreboardName(), skill).getScore() == 1,
                "母体召唤未写入本地冷却");
        test.assertFalse(world.getTrackedPlayers().contains(first.getScoreboardName()), "技能写入了世界计分板");
        first.discard();
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void plierDrops(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var tool = new ItemStack(PasterdreamModItems.PLIERS.get());
        int checked = 0;
        for (var entry : PasterdreamModBlocks.REGISTRY.getEntries()) {
            var state = entry.get().defaultBlockState();
            if (!state.is(AreaHarvest.PLANTS)) continue;
            var drops = Block.getDrops(state, test.getLevel(), test.absolutePos(BlockPos.ZERO), null, player, tool);
            int count = drops.stream().filter(stack -> stack.is(entry.get().asItem())).mapToInt(ItemStack::getCount).sum();
            test.assertTrue(count == 1, "钳子采集数量异常 " + entry.getId() + " " + count);
            checked++;
        }
        test.assertTrue(checked == 15, "钳子标签数量异常");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void membrane(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var membrane = new ItemStack(PasterdreamModItems.LIGHT_MOSS_PHANTOM_MEMBRANE.get());
        var pos = test.absolutePos(BlockPos.ZERO);
        for (var item : List.of(Items.IRON_CHESTPLATE, Items.ELYTRA)) {
            var chest = new ItemStack(item);
            chest.setDamageValue(8);
            player.setItemSlot(EquipmentSlot.CHEST, chest);
            membrane.getOrCreateTag().putDouble("time", 60);
            LightMossPhantomMembranePr0Procedure.execute(test.getLevel(), pos.getX(), pos.getY(), pos.getZ(), player, membrane);
            int expected = item == Items.ELYTRA ? (test.getLevel().getMaxLocalRawBrightness(pos) >= 7 ? 6 : 7) : 8;
            test.assertTrue(chest.getDamageValue() == expected, "光苔幻膜修复对象或光照倍率错误");
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void unusedNeedle(GameTestHelper test) {
        var player = test.makeMockSurvivalPlayer();
        var needle = new ItemStack(PasterdreamModItems.PALE_BONENEEDLE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, needle);
        float health = player.getHealth();
        PaleBoneneedlePr0Procedure.execute(test.getLevel(), 0, 0, 0, player, needle);
        test.assertTrue(player.getHealth() == health && needle.getCount() == 1, "梦境外消耗了骨针或生命");
        test.succeed();
    }
}
