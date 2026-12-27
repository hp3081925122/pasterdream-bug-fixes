package com.hp.pasterdreambugfix.mixin;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.pasterdream.event.BluePrintLoader;
import net.pasterdream.item.BlueprintItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlueprintItem.class, remap = false)
abstract class BlueprintItemMixin {
    // 图纸来自服务端数据包。沿用原开窗数据，仅在末尾附加页数，物品仍由容器同步。
    @Inject(method = "lambda$use$0", at = @At("RETURN"))
    private void pd$writePages(Player player, InteractionHand hand, FriendlyByteBuf data, CallbackInfo ci) {
        var blueprint = BluePrintLoader.get(((BlueprintItem) (Object) this).getBlueprintId());
        data.writeInt(blueprint == null ? 0 : blueprint.getMaxPage());
    }
}
