package io.github.alexf6.gastronomia;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada principal del mod Gastronomía.
 */
public class GastronomiaMod implements ModInitializer {
    public static final String MOD_ID = "gastronomia";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        GastronomiaConfig.get();
        ModBlocks.init();
        ModItems.init();
        ModOlla.init();
        ModWorldgen.init();
        ModLootModifiers.init();
        LegacyIds.init();
        LOGGER.info("Gastronomía inicializado correctamente.");
    }
}
