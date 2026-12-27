package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {
        net.pasterdream.jei.claypot.Claypot.class,
        net.pasterdream.jei.dreamcauldron.DreamCauldron.class,
        net.pasterdream.jei.shadowblastfurnace.BlastCategory.class,
        net.pasterdream.jei.weaponworkshop.WeaponworkshopCategory.class
}, remap = false)
abstract class JeiTitleMixin {
    @Redirect(method = "getTitle", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent pd$title(String text) {
        return switch (text) {
            case "陶盆" -> Component.translatable("block.pasterdream.claypan_1");
            case "精铸工坊" -> Component.translatable("block.pasterdream.weapon_workshop");
            case "暗影高炉" -> Component.translatable("block.pasterdream.shadow_blast_furnace");
            case "法术工厂" -> Component.translatable("block.pasterdream.dream_cauldron");
            default -> Component.literal(text);
        };
    }
}
