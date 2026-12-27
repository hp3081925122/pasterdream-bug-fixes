package com.hp.pasterdreambugfix.mixin;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(StructureTemplatePool.class)
public interface VillagePoolAccess {
    @Accessor("rawTemplates")
    List<Pair<StructurePoolElement, Integer>> pd$entries();

    @Mutable
    @Accessor("rawTemplates")
    void pd$setEntries(List<Pair<StructurePoolElement, Integer>> entries);

    @Accessor("templates")
    ObjectArrayList<StructurePoolElement> pd$expanded();

    @Mutable
    @Accessor("templates")
    void pd$setExpanded(ObjectArrayList<StructurePoolElement> expanded);

    @Accessor("maxSize")
    void pd$setMaxSize(int size);
}
