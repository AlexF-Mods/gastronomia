package io.github.alexf6.gastronomia;

import java.util.function.Function;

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
 * Registro de bloques de cultivo y plantas silvestres del mod.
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

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties wildPlantProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.DESTROY);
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
