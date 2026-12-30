package io.github.alexf6.gastronomia;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

/**
 * Registra en qué biomas crecen las plantas silvestres. Cuántas y dónde está en {@code worldgen/placed_feature}.
 */
public final class ModWorldgen {

    private static final Predicate<BiomeSelectionContext> JUNGLE = BiomeSelectors.tag(BiomeTags.IS_JUNGLE);
    private static final Predicate<BiomeSelectionContext> FOREST = BiomeSelectors.tag(BiomeTags.IS_FOREST);
    private static final Predicate<BiomeSelectionContext> HILL = BiomeSelectors.tag(BiomeTags.IS_HILL);
    private static final Predicate<BiomeSelectionContext> SAVANNA = BiomeSelectors.tag(BiomeTags.IS_SAVANNA);
    private static final Predicate<BiomeSelectionContext> PLAINS = BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
    private static final Predicate<BiomeSelectionContext> SWAMP = BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);

    public static void init() {
        add("wild_coffee_placed", JUNGLE.or(FOREST).or(HILL));
        add("wild_chili_placed", SAVANNA.or(JUNGLE).or(PLAINS));
        add("wild_yuca_placed", SAVANNA.or(JUNGLE).or(PLAINS));
        add("wild_maiz_placed", SAVANNA.or(PLAINS));
        add("wild_lulo_placed", FOREST.or(HILL));
        add("wild_maracuya_placed", JUNGLE.or(FOREST));
        add("wild_platano_placed", JUNGLE.or(SWAMP));
        add("mango_tree_placed", JUNGLE.or(SAVANNA).or(PLAINS));
    }

    private static void add(String feature, Predicate<BiomeSelectionContext> biomes) {
        BiomeModifications.addFeature(biomes, GenerationStep.Decoration.VEGETAL_DECORATION,
                ResourceKey.create(Registries.PLACED_FEATURE, GastronomiaMod.id(feature)));
    }

    private ModWorldgen() {}
}
