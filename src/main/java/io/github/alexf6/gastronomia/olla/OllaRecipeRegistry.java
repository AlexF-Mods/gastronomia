package io.github.alexf6.gastronomia.olla;

import io.github.alexf6.gastronomia.olla.OllaLogic.IngredientGroup;
import io.github.alexf6.gastronomia.olla.OllaLogic.RecipeSpec;

import java.util.ArrayList;
import java.util.List;

/** Catálogo de recetas de la Olla de barro. */
public final class OllaRecipeRegistry {

    private static final List<RecipeSpec> RECIPES = new ArrayList<>();

    private OllaRecipeRegistry() {
    }

    public static void init() {
        RECIPES.clear();

        IngredientGroup water = IngredientGroup.of("minecraft:water_bucket", "minecraft:potion");

        // 1. Aguapanela caliente: agua + azúcar o caña de azúcar
        RECIPES.add(new RecipeSpec(
                "aguapanela_caliente",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:sugar", "minecraft:sugar_cane")
                ),
                "gastronomia:aguapanela_caliente",
                1
        ));

        // 2. Caldo de costilla: agua + carne de res + papa
        RECIPES.add(new RecipeSpec(
                "caldo_costilla",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:beef", "minecraft:cooked_beef"),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato")
                ),
                "gastronomia:caldo_costilla",
                1
        ));

        // 3. Ajiaco santafereño: agua + pollo + papa + leche o zanahoria/bayas
        RECIPES.add(new RecipeSpec(
                "ajiaco",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:chicken", "minecraft:cooked_chicken"),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato"),
                        IngredientGroup.of("minecraft:milk_bucket", "minecraft:carrot", "minecraft:sweet_berries", "gastronomia:maiz")
                ),
                "gastronomia:ajiaco",
                1
        ));

        // 4. Sancocho trifásico: carne (res/cerdo/pollo) + papa + zanahoria + agua
        RECIPES.add(new RecipeSpec(
                "sancocho",
                List.of(
                        water,
                        IngredientGroup.of(
                                "minecraft:beef", "minecraft:cooked_beef",
                                "minecraft:porkchop", "minecraft:cooked_porkchop",
                                "minecraft:chicken", "minecraft:cooked_chicken"
                        ),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato", "gastronomia:yuca"),
                        IngredientGroup.of("minecraft:carrot", "minecraft:beetroot", "gastronomia:platano", "gastronomia:maiz")
                ),
                "gastronomia:sancocho",
                1
        ));

        // 5. Tinto en olla: agua + café tostado + azúcar
        RECIPES.add(new RecipeSpec(
                "tinto",
                List.of(
                        water,
                        IngredientGroup.of("gastronomia:roasted_coffee_beans"),
                        IngredientGroup.of("minecraft:sugar", "minecraft:sugar_cane")
                ),
                "gastronomia:tinto",
                2
        ));

        // 6. Empanadas con ají: ají + trigo + carne + papa
        RECIPES.add(new RecipeSpec(
                "empanada_aji",
                List.of(
                        IngredientGroup.of("gastronomia:chili_pepper"),
                        IngredientGroup.of("minecraft:wheat"),
                        IngredientGroup.of("minecraft:beef", "minecraft:porkchop"),
                        IngredientGroup.of("minecraft:potato")
                ),
                "gastronomia:empanada_aji",
                2
        ));

        // 7. Café campesino: agua + cacao + azúcar
        RECIPES.add(new RecipeSpec(
                "cafe_campesino",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:cocoa_beans"),
                        IngredientGroup.of("minecraft:sugar")
                ),
                "gastronomia:cafe_campesino",
                2
        ));

        IngredientGroup egg = IngredientGroup.of("minecraft:egg", "minecraft:brown_egg", "minecraft:blue_egg");

        // 8. Queso: leche cuajada
        RECIPES.add(new RecipeSpec("queso", List.of(IngredientGroup.of("minecraft:milk_bucket")), "gastronomia:queso", 2));

        // 9. Tamal: masa + carne + verdura, envuelto en hoja de plátano
        RECIPES.add(new RecipeSpec(
                "tamal",
                List.of(
                        IngredientGroup.of("gastronomia:masa_maiz"),
                        IngredientGroup.of(
                                "minecraft:porkchop", "minecraft:cooked_porkchop",
                                "minecraft:chicken", "minecraft:cooked_chicken"
                        ),
                        IngredientGroup.of("minecraft:carrot", "minecraft:potato"),
                        IngredientGroup.of("gastronomia:hoja_platano")
                ),
                "gastronomia:tamal",
                2
        ));

        // 10. Buñuelos: masa + queso + huevo
        RECIPES.add(new RecipeSpec(
                "bunuelo",
                List.of(IngredientGroup.of("gastronomia:masa_maiz"), IngredientGroup.of("gastronomia:queso"), egg),
                "gastronomia:bunuelo",
                4
        ));

        // 11. Arepa de huevo: arepa frita con un huevo dentro
        RECIPES.add(new RecipeSpec(
                "arepa_huevo", List.of(IngredientGroup.of("gastronomia:arepa"), egg), "gastronomia:arepa_huevo", 1));
    }

    public static List<RecipeSpec> getRecipes() {
        return List.copyOf(RECIPES);
    }
}
