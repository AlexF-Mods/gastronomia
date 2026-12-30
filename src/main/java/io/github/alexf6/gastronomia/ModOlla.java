package io.github.alexf6.gastronomia;

import io.github.alexf6.gastronomia.olla.ClayPotBlockEntity;
import io.github.alexf6.gastronomia.olla.ClayPotMenu;
import io.github.alexf6.gastronomia.olla.OllaRecipeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Registro de la entidad de bloque, el menú y las recetas de la Olla de barro. */
public final class ModOlla {

    public static final BlockEntityType<ClayPotBlockEntity> BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            GastronomiaMod.id("olla_barro"),
            FabricBlockEntityTypeBuilder.create(ClayPotBlockEntity::new, ModBlocks.OLLA_BARRO).build()
    );

    public static final MenuType<ClayPotMenu> MENU = Registry.register(
            BuiltInRegistries.MENU,
            GastronomiaMod.id("olla_barro"),
            new MenuType<>(ClayPotMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public static void init() {
        OllaRecipeRegistry.init();
    }

    private ModOlla() {
    }
}
