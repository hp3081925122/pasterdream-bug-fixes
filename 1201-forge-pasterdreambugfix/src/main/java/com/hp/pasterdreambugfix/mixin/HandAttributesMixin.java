package com.hp.pasterdreambugfix.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.pasterdream.init.PasterdreamModAttributes;
import net.pasterdream.init.PasterdreamModEnchantments;
import net.pasterdream.init.PasterdreamModItems;
import net.pasterdream.procedures.AttributesMindhandPr0Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

@Mixin(value = AttributesMindhandPr0Procedure.class, remap = false)
abstract class HandAttributesMixin {
    @Unique private static final TagKey<Item> pd$weapon = ItemTags.create(ResourceLocation.fromNamespaceAndPath("pasterdream", "paster_weapon"));
    @Unique private static final TagKey<Item> pd$tool = ItemTags.create(ResourceLocation.fromNamespaceAndPath("pasterdream", "paster_tool"));
    @Unique private static final TagKey<Item> pd$erosion = ItemTags.create(ResourceLocation.fromNamespaceAndPath("pasterdream", "shadow_erosion_tool"));
    @Unique private static final UUID[] pd$ids = {
            UUID.fromString("ba20fc3f-7e63-4f54-ac00-7bdbe07c231b"),
            UUID.fromString("0a7297cb-dc03-4b9b-9de6-500450e0f655"),
            UUID.fromString("ca7dd05d-0a01-479d-b143-e69811fd76ba"),
            UUID.fromString("b6e20f8a-699c-45c4-8dc6-e0374c480243"),
            UUID.fromString("28029167-e5ad-4793-b114-22e68749aab5"),
            UUID.fromString("ac285f47-aa8d-4bfb-9ba2-b0d37c503bab"),
            UUID.fromString("f1474901-2dee-429a-8296-5b253e06b747")
    };

    @Inject(method = "addAttributeModifier", at = @At("HEAD"), cancellable = true)
    private static void pd$attributes(ItemAttributeModifierEvent event, CallbackInfo ci) {
        ci.cancel();
        if (event.getSlotType() != EquipmentSlot.MAINHAND) return;
        var stack = event.getItemStack();
        var tag = stack.getTag();
        // 数值标签不能按字节判断。属性只在本次事件内传递，避免客户端和集成服互相覆盖。
        if (tag != null && (stack.is(pd$weapon) || stack.is(pd$tool))) {
            pd$add(event, Attributes.ATTACK_DAMAGE, 0, "paster_attack_damage", tag.getDouble("paster_attack_damage_number") * 0.1);
            pd$add(event, Attributes.ATTACK_SPEED, 1, "paster_attack_speed", tag.getDouble("paster_attack_speed_number") * 0.01);
            pd$add(event, Attributes.MOVEMENT_SPEED, 2, "paster_movement_speed", tag.getDouble("paster_movement_speed_number") * 0.001);
            pd$add(event, PasterdreamModAttributes.LUCK.get(), 3, "paster_luck", tag.getDouble("paster_luck_number") * 0.001);
        }
        if (stack.is(pd$erosion)) pd$add(event, ForgeMod.BLOCK_REACH.get(), 4, "paster_reach_distance", 0.5);
        if (stack.is(PasterdreamModItems.THERMAL_DAGGER.get())) pd$add(event, ForgeMod.SWIM_SPEED.get(), 5, "paster_swim_speed", 0.5);
        var enchant = PasterdreamModEnchantments.ENCHANTMENT_ATKSPD.get();
        int level = EnchantmentHelper.getItemEnchantmentLevel(enchant, stack);
        if (level != 0) pd$add(event, Attributes.ATTACK_SPEED, 6, "paster_attack_speed", 0.02 + level * 0.02);
    }

    @Unique
    private static void pd$add(ItemAttributeModifierEvent event, Attribute attribute, int index, String name, double amount) {
        if (amount != 0 && Double.isFinite(amount)) {
            event.addModifier(attribute, new AttributeModifier(pd$ids[index], name, amount, AttributeModifier.Operation.ADDITION));
        }
    }
}
