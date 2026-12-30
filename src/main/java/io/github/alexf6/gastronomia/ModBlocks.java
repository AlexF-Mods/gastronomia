package io.github.alexf6.gastronomia;

import java.util.function.Function;

import io.github.alexf6.gastronomia.olla.ClayPotBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Registro de cultivos, plantas silvestres y la Olla de barro del mod.
 */
public final class ModBlocks {

    public static final Block COFFEE_CROP = register(
            "coffee_crop",
            props -> new GastronomiaCropBlock(props, () -> ModItems.COFFEE_CHERRY),
            cropProperties()
    );

    public static final Block CHILI_CROP = register(
            "chili_crop",
            props -> new GastronomiaCropBlock(props, () -> ModItems.CHILI_SEEDS),
            cropProperties()
    );

    public static final Block WILD_COFFEE = register(
            "wild_coffee",
            WildCropBlock::new,
            wildPlantProperties()
    );

    public static final Block WILD_CHILI = register(
            "wild_chili",
            WildCropBlock::new,
            wildPlantProperties()
    );

    public static final Block OLLA_BARRO = register(
            "olla_barro",
            ClayPotBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .strength(1.5F, 4.0F)
                    .noOcclusion()
                    .sound(SoundType.DECORATED_POT)
    );

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties wildPlantProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED);
    }

    private static Block register(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, GastronomiaMod.id(name));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void init() {}

    private ModBlocks() {}
}
