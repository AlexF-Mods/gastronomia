package io.github.alexf6.gastronomia;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Ids que este contenido tenía cuando vivía en otro mod. Los alias hacen que los mundos guardados con el id viejo
 * carguen el nuevo; al volver a guardar queda escrito el nuevo. No se deben quitar.
 */
final class LegacyIds {

    private LegacyIds() {
    }

    /** Llamar después de registrar todo el contenido. */
    static void init() {
        alias(BuiltInRegistries.BLOCK, "puebloyparamo",
                "olla_barro");
        alias(BuiltInRegistries.BLOCK_ENTITY_TYPE, "puebloyparamo",
                "olla_barro");
        alias(BuiltInRegistries.ITEM, "puebloyparamo",
                "olla_barro",
                "aguapanela_caliente",
                "caldo_costilla",
                "ajiaco",
                "sancocho");
        alias(BuiltInRegistries.ITEM, "mitosyfauna",
                "mango_biche",
                "lulo",
                "maracuya",
                "cafe_campesino");
    }

    private static void alias(Registry<?> registry, String oldNamespace, String... paths) {
        for (String path : paths) {
            registry.addAlias(
                    Identifier.fromNamespaceAndPath(oldNamespace, path),
                    Identifier.fromNamespaceAndPath(GastronomiaMod.MOD_ID, path));
        }
    }
}
