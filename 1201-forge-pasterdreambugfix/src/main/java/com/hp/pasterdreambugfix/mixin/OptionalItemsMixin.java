package com.hp.pasterdreambugfix.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(TagLoader.class)
abstract class OptionalItemsMixin {
    @Shadow @Final private String directory;

    @Inject(method = "load", at = @At("RETURN"))
    private void pd$optionalIngredients(ResourceManager manager,
            CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> result) {
        if (!"tags/items".equals(directory)) return;
        String archive = ModList.get().getModFileById("pasterdream").getFile().getFileName();
        for (var group : result.getReturnValue().entrySet()) {
            String id = group.getKey().toString();
            boolean heart = "forge:sculk_heart".equals(id);
            if (!heart && !"pasterdream:delight_cooked_tag".equals(id)) continue;
            var entries = group.getValue();
            for (int i = 0; i < entries.size(); i++) {
                var source = entries.get(i);
                // 保留其他数据包自己的必填项、标签引用与移除指令。
                if (source.remove() || !(archive.equals(source.source()) || "mod:pasterdream".equals(source.source()))) continue;
                var entry = source.entry();
                if (!entry.isRequired() || entry.isTag()) continue;
                if (heart ? "silentsdelight:warden_heart".equals(entry.getId().toString())
                        : "farmersdelight".equals(entry.getId().getNamespace())) {
                    entries.set(i, new TagLoader.EntryWithSource(TagEntry.optionalElement(entry.getId()), source.source()));
                }
            }
        }
    }
}
