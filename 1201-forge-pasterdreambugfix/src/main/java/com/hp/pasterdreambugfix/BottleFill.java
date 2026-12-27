package com.hp.pasterdreambugfix;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.pasterdream.init.PasterdreamModBlocks;
import net.pasterdream.init.PasterdreamModItems;

public final class BottleFill {
    public static boolean fill(Player player, InteractionHand hand) {
        if (player == null) return false;
        var stack = player.getItemInHand(hand);
        boolean elixir = stack.is(PasterdreamModItems.ELIXIR_BOTTLE.get());
        if (!elixir && !stack.is(PasterdreamModItems.GLASSJAR.get())) return false;
        var level = player.level();
        var eye = player.getEyePosition(1);
        var hit = level.clip(new ClipContext(eye, eye.add(player.getViewVector(1).scale(5)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        var pos = hit.getBlockPos();
        if (hit.getType() != HitResult.Type.BLOCK || !level.mayInteract(player, pos)
                || !level.getFluidState(pos).createLegacyBlock().is(elixir ? PasterdreamModBlocks.MELTDREAM_LIQUID.get() : Blocks.WATER)) return false;
        if (!(level instanceof ServerLevel server)) return true;
        if (elixir && (!level.getBlockState(pos).is(PasterdreamModBlocks.MELTDREAM_LIQUID.get())
                || !level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3))) return false;
        // 保留余下空瓶的自定义名称和数据，使用副手时不触碰主手。
        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.swing(hand, true);
        var full = new ItemStack(elixir ? PasterdreamModItems.MELTDREAM_ELIXIR_BOTTLE.get() : PasterdreamModItems.WATER_GLASSJAR.get());
        if (stack.isEmpty()) player.setItemInHand(hand, full);
        else ItemHandlerHelper.giveItemToPlayer(player, full);
        server.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("item.bottle.fill")),
                SoundSource.NEUTRAL, 1F, 1F);
        return true;
    }
}
