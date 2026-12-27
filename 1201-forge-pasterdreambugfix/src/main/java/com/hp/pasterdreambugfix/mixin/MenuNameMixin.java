package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = {
        "net.pasterdream.block.DreamAccumulatorBlock$1",
        "net.pasterdream.block.DreamCauldronBlock$1",
        "net.pasterdream.block.DyedreamDeskBlock$1",
        "net.pasterdream.block.MeltdreamChestOpenBlock$1",
        "net.pasterdream.block.PicnicBasketBlock$1",
        "net.pasterdream.block.ResearchTableBlock$1",
        "net.pasterdream.block.ShadowDeskBlock$1",
        "net.pasterdream.block.WeaponWorkshopBlock$1",
        "net.pasterdream.block.WindmoorCrateBlock$1",
        "net.pasterdream.block.WorkshopAnvilBlock$1",
        "net.pasterdream.block.WorkshopBlastBlock$1",
        "net.pasterdream.item.BlueprintItem$1",
        "net.pasterdream.item.Dreamnotes0Item$1",
        "net.pasterdream.item.Dreamnotes10Item$1",
        "net.pasterdream.item.Dreamnotes11Item$1",
        "net.pasterdream.item.Dreamnotes12Item$1",
        "net.pasterdream.item.Dreamnotes13Item$1",
        "net.pasterdream.item.Dreamnotes14Item$1",
        "net.pasterdream.item.Dreamnotes1Item$1",
        "net.pasterdream.item.Dreamnotes2Item$1",
        "net.pasterdream.item.Dreamnotes3Item$1",
        "net.pasterdream.item.Dreamnotes4Item$1",
        "net.pasterdream.item.Dreamnotes5Item$1",
        "net.pasterdream.item.Dreamnotes6Item$1",
        "net.pasterdream.item.Dreamnotes7Item$1",
        "net.pasterdream.item.Dreamnotes8Item$1",
        "net.pasterdream.item.Dreamnotes9Item$1",
        "net.pasterdream.item.StorageBag0Item$1",
        "net.pasterdream.item.StorageBagItem$1",
        "net.pasterdream.procedures.ShadowChestPr0Procedure$1",
        "net.pasterdream.procedures.TheEndlessBookOfDreamSeekersPr0Procedure$1",
        "net.pasterdream.procedures.TrueShadowBedPr0Procedure$2"
}, remap = false)
abstract class MenuNameMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent pd$title(String fallback) {
        if (fallback.startsWith("Blueprint ")) {
            return Component.translatable("pasterdreambugfix.blueprint", fallback.substring(10));
        }
        String key = switch (getClass().getName()) {
            case "net.pasterdream.block.DreamAccumulatorBlock$1" -> "block.pasterdream.dream_accumulator";
            case "net.pasterdream.block.DreamCauldronBlock$1" -> "block.pasterdream.dream_cauldron";
            case "net.pasterdream.block.DyedreamDeskBlock$1" -> "block.pasterdream.dyedream_desk";
            case "net.pasterdream.block.MeltdreamChestOpenBlock$1" -> "block.pasterdream.meltdream_chest_open";
            case "net.pasterdream.block.PicnicBasketBlock$1" -> "block.pasterdream.picnic_basket";
            case "net.pasterdream.block.ResearchTableBlock$1" -> "block.pasterdream.research_table";
            case "net.pasterdream.block.ShadowDeskBlock$1" -> "block.pasterdream.shadow_desk";
            case "net.pasterdream.block.WeaponWorkshopBlock$1" -> "block.pasterdream.weapon_workshop";
            case "net.pasterdream.block.WindmoorCrateBlock$1" -> "block.pasterdream.windmoor_crate";
            case "net.pasterdream.block.WorkshopAnvilBlock$1" -> "block.pasterdream.workshop_anvil";
            case "net.pasterdream.block.WorkshopBlastBlock$1" -> "block.pasterdream.workshop_blast";
            case "net.pasterdream.item.Dreamnotes0Item$1" -> "item.pasterdream.dreamnotes_0";
            case "net.pasterdream.item.Dreamnotes10Item$1" -> "item.pasterdream.dreamnotes_10";
            case "net.pasterdream.item.Dreamnotes11Item$1" -> "item.pasterdream.dreamnotes_11";
            case "net.pasterdream.item.Dreamnotes12Item$1" -> "item.pasterdream.dreamnotes_12";
            case "net.pasterdream.item.Dreamnotes13Item$1" -> "item.pasterdream.dreamnotes_13";
            case "net.pasterdream.item.Dreamnotes14Item$1" -> "item.pasterdream.dreamnotes_14";
            case "net.pasterdream.item.Dreamnotes1Item$1" -> "item.pasterdream.dreamnotes_1";
            case "net.pasterdream.item.Dreamnotes2Item$1" -> "item.pasterdream.dreamnotes_2";
            case "net.pasterdream.item.Dreamnotes3Item$1" -> "item.pasterdream.dreamnotes_3";
            case "net.pasterdream.item.Dreamnotes4Item$1" -> "item.pasterdream.dreamnotes_4";
            case "net.pasterdream.item.Dreamnotes5Item$1" -> "item.pasterdream.dreamnotes_5";
            case "net.pasterdream.item.Dreamnotes6Item$1" -> "item.pasterdream.dreamnotes_6";
            case "net.pasterdream.item.Dreamnotes7Item$1" -> "item.pasterdream.dreamnotes_7";
            case "net.pasterdream.item.Dreamnotes8Item$1" -> "item.pasterdream.dreamnotes_8";
            case "net.pasterdream.item.Dreamnotes9Item$1" -> "item.pasterdream.dreamnotes_9";
            case "net.pasterdream.item.StorageBag0Item$1" -> "item.pasterdream.storage_bag_0";
            case "net.pasterdream.item.StorageBagItem$1" -> "item.pasterdream.storage_bag";
            case "net.pasterdream.procedures.ShadowChestPr0Procedure$1" -> "block.pasterdream.shadow_chest";
            case "net.pasterdream.procedures.TheEndlessBookOfDreamSeekersPr0Procedure$1" -> "block.pasterdream.the_endless_book_of_dream_seekers";
            case "net.pasterdream.procedures.TrueShadowBedPr0Procedure$2" -> "gui.pasterdream.shadow_select_end.label_qing_gen_ju_zi_ji_de_di_zhi_jue_zuo_chu_xuan_ze";
            default -> null;
        };
        return key == null ? Component.literal(fallback) : Component.translatableWithFallback(key, fallback);
    }
}
