package io.github.alexf6.gastronomia.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Recoger el fruto sin dañar la planta. Lo que sale está en {@code loot_table/harvest/<bloque>.json}. */
final class Harvest {

    private Harvest() {
    }

    static void pick(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        Block.dropFromBlockInteractLootTable(
                level,
                ResourceKey.create(Registries.LOOT_TABLE, BuiltInRegistries.BLOCK.getKey(state.getBlock()).withPrefix("harvest/")),
                pos, state, null, null, player,
                (world, stack) -> Block.popResource(world, pos, stack));
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
                1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
    }
}
