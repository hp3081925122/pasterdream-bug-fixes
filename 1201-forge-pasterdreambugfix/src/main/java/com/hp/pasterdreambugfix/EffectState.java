package com.hp.pasterdreambugfix;

import net.minecraft.world.entity.LivingEntity;
import net.pasterdream.init.PasterdreamModMobEffects;

public interface EffectState {
    int pd$revision();
    boolean pd$armorBoost();
    void pd$markArmorBoost();

    static boolean hasArmorEffect(LivingEntity entity) {
        return entity.hasEffect(PasterdreamModMobEffects.DYEDREAM_ARMOR_BUFF.get())
                || entity.hasEffect(PasterdreamModMobEffects.SCULK_ARMOR_BUFF.get());
    }
}
