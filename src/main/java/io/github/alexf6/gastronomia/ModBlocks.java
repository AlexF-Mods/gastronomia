package io.github.alexf6.gastronomia;

import java.util.function.Function;
import java.util.function.Supplier;

import io.github.alexf6.gastronomia.olla.ClayPotBlock;
import io.github.alexf6.gastronomia.plant.MangoLeavesBlock;
import io.github.alexf6.gastronomia.plant.MangoSaplingBlock;
import io.github.alexf6.gastronomia.plant.TallPlantBlock;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ItemLike;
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

    /** Los mismos valores que las hojas del juego. */
    private static final int LEAVES_IGNITE = 30;
    private static final int LEAVES_BURN = 60;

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

    public static final Block YUCA_CROP = register(
            "yuca_crop",
            props -> new GastronomiaCropBlock(props, () -> ModItems.YUCA),
            cropProperties()
    );

    public static final Block WILD_YUCA = register("wild_yuca", WildCropBlock::new, wildPlantProperties());

    // Matas altas: el maíz se arranca; las demás se cosechan una y otra vez
    public static final Block MATA_MAIZ = registerTallPlant("mata_maiz", () -> ModItems.MAIZ, false);
    public static final Block MATA_LULO = registerTallPlant("mata_lulo", () -> ModItems.SEMILLAS_LULO, true);
    public static final Block MATA_MARACUYA = registerTallPlant("mata_maracuya", () -> ModItems.SEMILLAS_MARACUYA, true);
    public static final Block MATA_PLATANO = registerTallPlant("mata_platano", () -> ModItems.HIJUELO_PLATANO, true);

    public static final Block MANGO_SAPLING = register("mango_sapling", MangoSaplingBlock::new, cropProperties().sound(SoundType.GRASS));
    public static final Block MANGO_LEAVES = register(
            "mango_leaves",
            MangoLeavesBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> type == EntityTypes.OCELOT || type == EntityTypes.PARROT)
                    .isSuffocating((state, level, pos) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.POPPED)
                    .isRedstoneConductor((state, level, pos) -> false)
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

    private static Block registerTallPlant(String name, Supplier<ItemLike> seed, boolean perennial) {
        return register(name, props -> new TallPlantBlock(props, seed, perennial), cropProperties());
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

    public static void init() {
        FlammableBlockRegistry.getDefaultInstance().add(MANGO_LEAVES, LEAVES_IGNITE, LEAVES_BURN);
    }

    private ModBlocks() {}
}
