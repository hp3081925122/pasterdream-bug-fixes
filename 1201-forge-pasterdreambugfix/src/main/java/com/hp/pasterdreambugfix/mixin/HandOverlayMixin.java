package com.hp.pasterdreambugfix.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.pasterdream.mixin.BossHealthOverlayMixin;
import net.pasterdream.utils.AmarokUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;

import java.util.Map;
import java.util.UUID;

@Mixin(value = AmarokUtil.class, remap = false)
abstract class HandOverlayMixin {
    @Unique private static String pd$language;

    @Inject(method = "renderTick", at = @At("HEAD"), cancellable = true)
    private static void pd$clean(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        ci.cancel();
        var mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.START || mc.player == null) return;
        var tag = mc.player.getPersistentData();
        if (!tag.contains("left_hand_id") && !tag.contains("right_hand_id")
                && !tag.contains("left_hand_hp") && !tag.contains("right_hand_hp")) return;
        var bars = ((BossHealthOverlayMixin) mc.gui.getBossOverlay()).getEvents();
        pd$clearMissing(tag, bars, "left_hand_id", "left_hand_hp");
        pd$clearMissing(tag, bars, "right_hand_id", "right_hand_hp");
    }

    @Unique
    private static void pd$clearMissing(CompoundTag tag, Map<UUID, ?> bars, String id, String hp) {
        if (tag.hasUUID(id) && bars.containsKey(tag.getUUID(id))) return;
        tag.remove(id);
        tag.remove(hp);
    }

    @Inject(method = "onBossBarRender", at = @At("HEAD"), cancellable = true)
    private static void pd$languageChange(CustomizeGuiOverlayEvent.BossEventProgress event, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) {
            ci.cancel();
            return;
        }
        String selected = mc.getLanguageManager().getSelected();
        if (!selected.equals(pd$language)) {
            pd$language = selected;
            AmarokUtil.left_name = null;
            AmarokUtil.right_name = null;
        }
    }
}
