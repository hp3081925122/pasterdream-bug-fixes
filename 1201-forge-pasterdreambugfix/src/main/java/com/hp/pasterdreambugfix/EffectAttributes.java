package com.hp.pasterdreambugfix;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.pasterdream.init.PasterdreamModAttributes;
import net.pasterdream.init.PasterdreamModMobEffects;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class EffectAttributes {
    private static final UUID FLARE = UUID.fromString("e09755ca-c81e-4312-9a79-9da16008471a");
    private static final UUID GRAIL = UUID.fromString("b25ee8f8-f375-46ac-9021-03c24b81967d");
    private static final UUID LETHARGY = UUID.fromString("874d2aa0-a526-40b6-9b89-be95c4497225");
    private static final UUID MEMENTO = UUID.fromString("806c1067-5fa0-47c1-9558-09e30c0d2319");
    private static final UUID RAPID = UUID.fromString("ffc86fd3-1e91-46cd-86da-684772e45187");
    private static final UUID SNOW = UUID.fromString("472c7bfb-4ebe-45c9-bbac-19e2bf547f5d");
    private static final UUID TRANCE = UUID.fromString("1d5b5b92-faa6-44d2-82b5-f72727116aa7");

    private EffectAttributes() {}

    private record Bonus(Supplier<Attribute> type, double amount) {}

    private record Group(Supplier<MobEffect> effect, UUID id, boolean playersOnly, Bonus... bonuses) {}

    // 同一效果在不同属性上可以共用标识，所有数值均为原包固定加减量，不随药水等级缩放。
    private static final List<Group> GROUPS = List.of(
            new Group(PasterdreamModMobEffects.FLAREUP_BUFF, FLARE, false,
                    new Bonus(() -> Attributes.ATTACK_DAMAGE, 3), new Bonus(() -> Attributes.ATTACK_SPEED, 0.2),
                    new Bonus(PasterdreamModAttributes.SKILLMULTIPLIER, 0.5), new Bonus(PasterdreamModAttributes.SKILLCD, -0.1)),
            new Group(PasterdreamModMobEffects.GRAIL_BUFF, GRAIL, false,
                    new Bonus(() -> Attributes.MAX_HEALTH, 20)),
            new Group(PasterdreamModMobEffects.LETHARGY_BUFF, LETHARGY, true,
                    new Bonus(PasterdreamModAttributes.TELEPORTATIONCD, 0.5), new Bonus(() -> Attributes.MOVEMENT_SPEED, -0.01),
                    new Bonus(() -> Attributes.ATTACK_SPEED, -0.1), new Bonus(PasterdreamModAttributes.SKILLCD, 0.2)),
            new Group(PasterdreamModMobEffects.MEMENTO_BUFF, MEMENTO, false,
                    new Bonus(PasterdreamModAttributes.LUCK, 10)),
            new Group(PasterdreamModMobEffects.RAPID_REACTION, RAPID, false,
                    new Bonus(PasterdreamModAttributes.TELEPORTATIONCD, -0.2)),
            new Group(PasterdreamModMobEffects.SNOW_VOW_BUFF, SNOW, false,
                    new Bonus(PasterdreamModAttributes.LUCK, 3)),
            new Group(PasterdreamModMobEffects.TRANCE_BUFF, TRANCE, true,
                    new Bonus(PasterdreamModAttributes.TELEPORTATIONCD, 1), new Bonus(() -> Attributes.MOVEMENT_SPEED, -0.02),
                    new Bonus(() -> Attributes.ATTACK_SPEED, -0.2), new Bonus(() -> Attributes.ATTACK_DAMAGE, -1),
                    new Bonus(PasterdreamModAttributes.SKILLCD, 0.5)));

    public static void update(MobEffect effect, LivingEntity entity, boolean apply) {
        for (Group group : GROUPS) {
            if (group.effect.get() != effect) continue;
            if (group.playersOnly && !(entity instanceof Player)) return;
            String key = "pasterdreambugfix:" + group.id;
            var data = entity.getPersistentData();
            boolean tracked = data.getBoolean(key);
            for (Bonus bonus : group.bonuses) {
                var attribute = entity.getAttribute(bonus.type.get());
                if (attribute == null) continue;
                if (apply) {
                    // 与原版效果一样随属性存档，重新登录后仍可按标识精确移除。
                    if (attribute.getModifier(group.id) == null) {
                        attribute.addPermanentModifier(new AttributeModifier(group.id, key, bonus.amount,
                                AttributeModifier.Operation.ADDITION));
                    }
                } else if (attribute.getModifier(group.id) != null) {
                    attribute.removeModifier(group.id);
                } else if (!tracked && !group.id.equals(MEMENTO)) {
                    // 安装补丁前已生效的旧药水沿用原有退还逻辑。祈愿的历史叠加次数无法推算。
                    attribute.setBaseValue(attribute.getBaseValue() - bonus.amount);
                }
            }
            if (apply) data.putBoolean(key, true);
            else data.remove(key);
            return;
        }
    }

    // 三处旧过程只看基础值，补回本模组药水的加减量，避免把其他装备加成重复算入。
    public static double skillBase(AttributeInstance attribute) {
        double value = attribute.getBaseValue();
        for (Group group : GROUPS) {
            var modifier = attribute.getModifier(group.id);
            if (modifier != null) value += modifier.getAmount();
        }
        return value;
    }
}
