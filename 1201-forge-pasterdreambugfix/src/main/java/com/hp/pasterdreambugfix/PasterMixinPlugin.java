package com.hp.pasterdreambugfix;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.nio.file.Files;
import java.util.List;
import java.util.Set;

public final class PasterMixinPlugin implements IMixinConfigPlugin {
    private boolean supported;
    private boolean legacyBlueprint;

    @Override
    public void onLoad(String mixinPackage) {
        var mod = LoadingModList.get().getModFileById("pasterdream");
        supported = mod != null && Files.isRegularFile(mod.getFile().findResource("net/pasterdream/item/BlueprintItem.class"))
                && Files.isRegularFile(mod.getFile().findResource("net/pasterdream/world/SanHelper.class"));
        legacyBlueprint = !supported && mod != null
                && Files.isRegularFile(mod.getFile().findResource("net/pasterdream/procedures/Blueprint0Pr0Procedure.class"))
                && Files.isRegularFile(mod.getFile().findResource("net/pasterdream/procedures/Blueprint1Pr0Procedure.class"))
                && Files.isRegularFile(mod.getFile().findResource("net/pasterdream/world/inventory/BlueprintGui0Menu.class"));
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".JeiTitleMixin") && LoadingModList.get().getModFileById("jei") == null) return false;
        if (mixin.endsWith(".WindJourneyEntryMixin") || mixin.endsWith(".VillageBuildingMixin")
                || mixin.endsWith(".VillagePoolAccess") || mixin.endsWith(".VillageTemplateAccess")) {
            return supported || legacyBlueprint;
        }
        return mixin.endsWith(".LegacyBlueprintMixin") ? legacyBlueprint : supported;
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public List<String> getMixins() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
