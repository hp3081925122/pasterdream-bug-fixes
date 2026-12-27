package com.hp.pasterdreambugfix.mixin;

import net.pasterdream.init.ItemAnimationFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = ItemAnimationFactory.class, remap = false)
abstract class ServerAnimationMixin {
    /**
     * @author hp
     * @reason 专用服务端没有手持物渲染器，计算栈帧时也不能引用该客户端类型。
     */
    @Overwrite
    public static void disableUseAnim() {
    }
}
