package io.github.alexf6.gastronomia.plant;

import io.github.alexf6.gastronomia.GastronomiaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Brote del palo de mango. El árbol está en {@code worldgen/feature/mango_tree.json}. */
public class MangoSaplingBlock extends SaplingBlock {

    private static final ResourceKey<Feature> TREE = ResourceKey.create(Registries.FEATURE, GastronomiaMod.id("mango_tree"));
    private static final TreeGrower GROWER = new TreeGrower(
            GastronomiaMod.MOD_ID + ":mango", WeightedList.of(TREE), WeightedList.of(), WeightedList.of(), TREE);

    public MangoSaplingBlock(BlockBehaviour.Properties properties) {
        super(GROWER, properties);
    }
}
