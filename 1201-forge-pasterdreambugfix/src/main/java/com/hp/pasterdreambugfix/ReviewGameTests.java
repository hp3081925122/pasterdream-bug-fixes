package com.hp.pasterdreambugfix;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.pasterdream.PasterdreamMod;
import net.pasterdream.block.entity.DreamCauldronTileEntity;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.init.PasterdreamModMobEffects;
import net.pasterdream.procedures.ArmorBuffPr0Procedure;
import net.pasterdream.procedures.DreamCauldronPr0Procedure;
import net.pasterdream.procedures.GoldenrodTeaBuffPr0Procedure;
import net.pasterdream.procedures.HealthboostArmorPr0Procedure;
import net.pasterdream.procedures.ShadowNpc0Pr0Procedure;
import net.pasterdream.procedures.TwilightLanternPr1Procedure;

import java.util.List;
import java.util.UUID;

@GameTestHolder(Pasterdreambugfix.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ReviewGameTests {
    @GameTest(template = "empty")
    public static void cauldronRefund(GameTestHelper test) {
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.DREAM_CAULDRON.get());
        var pot = (DreamCauldronTileEntity) test.getBlockEntity(BlockPos.ZERO);
        var p = pot.getBlockPos();
        var tank = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new);
        var side = pot.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElseThrow(IllegalStateException::new);
        for (int slot : new int[]{5, 6}) {
            test.assertTrue(side.insertItem(slot, new ItemStack(Items.DIAMOND, 3), false).getCount() == 3
                    && pot.getItem(slot).isEmpty(), "输出槽允许自动输入");
        }
        var liquid = new ItemStack(PasterdreamModItems.MELTDREAM_LIQUID_BUCKET.get());
        pot.setItem(4, liquid);
        var tagged = new ItemStack(Items.BUCKET);
        tagged.getOrCreateTag().putInt("audit", 42);
        for (var old : List.of(new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.BUCKET, 16), tagged)) {
            pot.setItem(5, old.copy());
            DreamCauldronPr0Procedure.execute(test.getLevel(), p.getX(), p.getY(), p.getZ());
            test.assertTrue(ItemStack.matches(old, pot.getItem(5)) && pot.getItem(4).getCount() == 1
                    && tank.getFluidInTank(0).isEmpty(), "退桶受阻时仍改变物品或液体");
        }
        pot.setItem(5, new ItemStack(Items.BUCKET, 15));
        DreamCauldronPr0Procedure.execute(test.getLevel(), p.getX(), p.getY(), p.getZ());
        test.assertTrue(pot.getItem(4).isEmpty() && pot.getItem(5).is(Items.BUCKET)
                && pot.getItem(5).getCount() == 16 && tank.getFluidInTank(0).getAmount() == 1000, "解除阻塞后补液错误");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void firstGift(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var profile = new GameProfile(UUID.randomUUID(), "GiftTest");
        var original = new FakePlayer(level, profile);
        var respawned = new FakePlayer(level, profile);
        var callback = ShadowNpc0Pr0Procedure.class.getDeclaredMethod("lambda$execute$10", Entity.class,
                LevelAccessor.class, double.class, double.class, double.class);
        callback.setAccessible(true);
        var p = test.absolutePos(new BlockPos(1, 1, 1));
        var area = new AABB(p).inflate(1);
        callback.invoke(null, original, level, (double) p.getX(), (double) p.getY(), (double) p.getZ());
        test.assertTrue(StoryProgress.receivedGift(original), "未记录金块发放");
        original.remove(Entity.RemovalReason.DISCARDED);
        respawned.restoreFrom(original, false);
        callback.invoke(null, respawned, level, (double) p.getX(), (double) p.getY(), (double) p.getZ());
        test.assertTrue(level.getEntitiesOfClass(ItemEntity.class, area, e -> e.getItem().is(Items.GOLD_BLOCK)).size() == 1,
                "重生后重复生成金块");
        var legacy = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "OldGift"));
        legacy.getPersistentData().putBoolean("pasterdreambugfix:firstGift", true);
        var copy = new FakePlayer(level, legacy.getGameProfile());
        copy.restoreFrom(legacy, false);
        test.assertTrue(StoryProgress.receivedGift(copy), "未迁移旧礼物标记");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void legacyLantern(GameTestHelper test) {
        test.setBlock(BlockPos.ZERO, PasterdreamModBlocks.TWILIGHT_LANTERN.get());
        var lantern = test.getBlockEntity(BlockPos.ZERO);
        var p = lantern.getBlockPos();
        var data = lantern.getPersistentData();
        data.putBoolean("switch", true);
        data.putDouble("number", 127);
        TwilightLanternPr1Procedure.execute(test.getLevel(), p.getX(), p.getY(), p.getZ());
        test.assertTrue(data.getDouble("number") == 128 && data.getBoolean("switch")
                && data.getLong("pasterdreambugfix:resonance") == test.getLevel().getGameTime() + 40, "旧波次未按剩余时间续接");
        for (int wave : new int[]{129, 150}) {
            data.remove("pasterdreambugfix:resonance");
            data.putBoolean("switch", true);
            data.putDouble("number", wave);
            TwilightLanternPr1Procedure.execute(test.getLevel(), p.getX(), p.getY(), p.getZ());
            test.assertFalse(data.getBoolean("switch") || data.contains("pasterdreambugfix:resonance"), "旧仪式未解除占用");
        }
        test.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void resonanceTiming(GameTestHelper test) {
        var level = test.getLevel();
        var player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "LanternTest"));
        var advancement = player.server.getAdvancements().getAdvancement(
                ResourceLocation.fromNamespaceAndPath("pasterdream", "achievement_hide_9"));
        var progress = player.getAdvancements().getOrStartProgress(advancement);
        boolean[] observed = new boolean[2];
        StoryProgress.scheduleResonance(player);
        PasterdreamMod.queueServerWork(99, () -> observed[0] = !progress.isDone());
        PasterdreamMod.queueServerWork(100, () -> observed[1] = progress.isDone());
        test.runAfterDelay(102, () -> {
            test.assertTrue(observed[0] && observed[1], "共鸣进度未按 100 刻授予");
            test.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void externalBoost(GameTestHelper test) {
        var external = test.makeMockSurvivalPlayer();
        var hp = MobEffects.HEALTH_BOOST;
        external.addEffect(new MobEffectInstance(hp, 600, 2));
        ArmorBuffPr0Procedure.execute(external);
        var owner = test.makeMockSurvivalPlayer();
        var armor = PasterdreamModMobEffects.DYEDREAM_ARMOR_BUFF.get();
        owner.addEffect(new MobEffectInstance(armor, 100));
        HealthboostArmorPr0Procedure.execute(owner);
        test.runAfterDelay(2, () -> {
            test.assertTrue(external.hasEffect(hp) && external.getEffect(hp).getAmplifier() == 2, "外部生命提升被删除");
            var boost = owner.getEffect(hp);
            test.assertTrue(boost != null && ((EffectState) boost).pd$armorBoost(), "套装未记录来源");
            var saved = boost.save(new CompoundTag());
            var loaded = MobEffectInstance.load(saved);
            test.assertTrue(((EffectState) loaded).pd$armorBoost(), "保存后套装来源丢失");
            owner.removeEffect(armor);
            owner.addEffect(new MobEffectInstance(hp, 600, 2));
            var other = test.makeMockSurvivalPlayer();
            other.addEffect(loaded);
            ArmorBuffPr0Procedure.execute(other);
            test.runAfterDelay(2, () -> {
                test.assertTrue(owner.hasEffect(hp) && owner.getEffect(hp).getAmplifier() == 2
                        && !owner.getEffect(hp).save(new CompoundTag()).contains("HiddenEffect"), "外部升级丢失或隐藏套装残留");
                test.assertFalse(other.hasEffect(hp), "卸装残留自有生命提升");
                test.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void refreshedEffect(GameTestHelper test) {
        var hunger = MobEffects.HUNGER;
        var control = test.makeMockSurvivalPlayer();
        var upgraded = test.makeMockSurvivalPlayer();
        var renewed = test.makeMockSurvivalPlayer();
        var hidden = test.makeMockSurvivalPlayer();
        for (var player : List.of(control, upgraded, renewed, hidden)) {
            player.addEffect(new MobEffectInstance(hunger, 30, player == hidden ? 2 : 0));
            GoldenrodTeaBuffPr0Procedure.execute(player);
        }
        upgraded.addEffect(new MobEffectInstance(hunger, 600, 2));
        renewed.addEffect(new MobEffectInstance(hunger, 600, 0));
        hidden.addEffect(new MobEffectInstance(hunger, 600, 0));
        test.runAfterDelay(2, () -> {
            test.assertFalse(control.hasEffect(hunger), "正常净化失效");
            test.assertTrue(upgraded.hasEffect(hunger) && upgraded.getEffect(hunger).getAmplifier() == 2, "升级被误删");
            test.assertTrue(renewed.hasEffect(hunger) && renewed.getEffect(hunger).getDuration() > 30, "续期被误删");
            test.assertTrue(hidden.hasEffect(hunger) && hidden.getEffect(hunger).save(new CompoundTag()).contains("HiddenEffect"),
                    "隐藏效果被误删");
            test.succeed();
        });
    }
}
