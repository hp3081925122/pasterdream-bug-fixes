package com.hp.pasterdreambugfix.mixin;

import com.hp.pasterdreambugfix.SkillState;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = {
        net.pasterdream.entity.AaroncosLefthand0Entity.class,
        net.pasterdream.entity.AaroncosRighthand0Entity.class,
        net.pasterdream.entity.BlackBeetleMotherEntity.class,
        net.pasterdream.entity.CrazyTerrorbeakEntity.class,
        net.pasterdream.entity.ShadowSquealGhost0Entity.class,
        net.pasterdream.entity.TerrorbeakEntity.class
}, remap = false)
abstract class SkillStateMixin implements SkillState {
    @Unique private Scoreboard pd$local;

    @Override
    public Scoreboard pd$skills() {
        if (pd$local == null) pd$local = new Scoreboard();
        return pd$local;
    }
}
