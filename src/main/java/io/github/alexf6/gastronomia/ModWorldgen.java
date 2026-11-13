package io.github.alexf6.gastronomia;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Registra la generación natural de plantas silvestres de café y ají en biomas compatibles.
 */
public final class ModWorldgen {

    public static final ResourceKey<PlacedFeature> WILD_COFFEE_PLACED = ResourceKey.create(
            Registries.PLACED_FEATURE,
            GastronomiaMod.id("wild_coffee_placed")
    );

    public static final ResourceKey<PlacedFeature> WILD_CHILI_PLACED = ResourceKey.create(
            Registries.PLACED_FEATURE,
            GastronomiaMod.id("wild_chili_placed")
    );

    public static void init() {
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE)
                        .or(BiomeSelectors.tag(BiomeTags.IS_FOREST))
                        .or(BiomeSelectors.tag(BiomeTags.IS_HILL)),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                WILD_COFFEE_PLACED
        );

        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_SAVANNA)
                        .or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))
                        .or(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS)),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                WILD_CHILI_PLACED
        );
    }

    private ModWorldgen() {}
}
