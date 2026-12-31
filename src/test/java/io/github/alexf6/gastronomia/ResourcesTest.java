package io.github.alexf6.gastronomia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import io.github.alexf6.gastronomia.olla.OllaLogic;
import io.github.alexf6.gastronomia.olla.OllaRecipeRegistry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Referencias rotas entre modelos, texturas y traducciones: se detectan aquí, no jugando. */
class ResourcesTest {

    private static final String ID = "gastronomia";
    private static final Path ROOT = Path.of("src/main/resources");
    private static final Path ASSETS = ROOT.resolve("assets/" + ID);
    private static final Pattern REFERENCE = Pattern.compile("\"" + ID + ":((?:block|item)/[a-z0-9_/]+)\"");

    @Test
    void everyModelAndTextureReferenceExists() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String folder : List.of("items", "blockstates", "models")) {
            for (Path file : jsonFiles(ASSETS.resolve(folder))) {
                Matcher m = REFERENCE.matcher(Files.readString(file));
                while (m.find()) {
                    if (!Files.exists(ASSETS.resolve("models/" + m.group(1) + ".json"))
                            && !Files.exists(ASSETS.resolve("textures/" + m.group(1) + ".png"))) {
                        missing.add(file + " -> " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void everyItemHasANameAndAllLanguagesShareTheSameKeys() throws IOException {
        Set<String> base = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ASSETS.resolve("lang"))) {
            assertEquals(base, keys(file), file.toString());
        }
        for (Path file : jsonFiles(ASSETS.resolve("items"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(base.contains("item." + ID + "." + name) || base.contains("block." + ID + "." + name), name);
        }
    }

    /** Desde 26.3 la lluvia usa esta etiqueta, no la forma del bloque. La detiene la olla; las matas no tienen colisión. */
    @Test
    void rainDoesNotFallThroughTheClayPot() throws IOException {
        String tag = Files.readString(ROOT.resolve("data/minecraft/tags/block/blocks_motion_no_leaves.json"));
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertEquals(name.equals("olla_barro"), tag.contains("\"" + ID + ":" + name + "\""), name);
        }
    }

    @Test
    void everyBlockDropsSomething() throws IOException {
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            assertTrue(Files.exists(ROOT.resolve("data/" + ID + "/loot_table/blocks/" + file.getFileName())), file.toString());
        }
    }

    private static Set<String> keys(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet();
    }

    private static List<Path> jsonFiles(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(f -> f.toString().endsWith(".json")).toList();
        }
    }

    /** Sin este filtro la planta reemplaza el bloque sólido que encuentre, incluidas las aldeas. */
    @Test
    void wildCropsOnlyGrowInAirAboveSoil() throws IOException {
        for (Path file : jsonFiles(ROOT.resolve("data/" + ID + "/worldgen/placed_feature"))) {
            String json = Files.readString(file);
            assertTrue(json.contains("block_predicate_filter") && json.contains("minecraft:air")
                    && json.contains("minecraft:grass_block"), file.toString());
        }
    }

    @Test
    void everyAdvancementIsTranslated() throws IOException {
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ROOT.resolve("data/" + ID + "/advancement"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(texts.contains("advancements." + ID + "." + name + ".title"), name);
            assertTrue(texts.contains("advancements." + ID + "." + name + ".description"), name);
        }
    }

    /** Recetas, botín, logros y olla solo nombran ítems que existen. */
    @Test
    void everyReferencedItemExists() throws IOException {
        List<String> texts = new ArrayList<>();
        for (String folder : List.of("recipe", "loot_table", "advancement")) {
            for (Path file : jsonFiles(ROOT.resolve("data/" + ID + "/" + folder))) {
                texts.add(Files.readString(file));
            }
        }
        OllaRecipeRegistry.init();
        for (OllaLogic.RecipeSpec recipe : OllaRecipeRegistry.getRecipes()) {
            texts.add("\"" + recipe.resultItemId() + "\"");
            recipe.requirements().forEach(group -> group.acceptedIds().forEach(id -> texts.add("\"" + id + "\"")));
        }
        Pattern item = Pattern.compile("\"" + ID + ":([a-z0-9_]+)\"");
        List<String> missing = new ArrayList<>();
        for (String text : texts) {
            Matcher m = item.matcher(text);
            while (m.find()) {
                String name = m.group(1);
                if (!Files.exists(ASSETS.resolve("items/" + name + ".json")) && !Files.exists(ASSETS.resolve("blockstates/" + name + ".json"))
                        && !Files.exists(ROOT.resolve("data/" + ID + "/advancement/" + name + ".json"))) {
                    missing.add(name);
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    /** Si dos platos comparten ingredientes gana el primero, pero todos se pueden cocinar de alguna forma. */
    @Test
    void everyPotDishCanBeCooked() {
        OllaRecipeRegistry.init();
        List<OllaLogic.RecipeSpec> recipes = OllaRecipeRegistry.getRecipes();
        for (OllaLogic.RecipeSpec recipe : recipes) {
            assertTrue(combinations(recipe.requirements()).stream()
                    .anyMatch(c -> OllaLogic.findMatchingRecipe(c, recipes, "", 0, 16).filter(recipe::equals).isPresent()), recipe.recipeId());
        }
    }

    private static List<List<String>> combinations(List<OllaLogic.IngredientGroup> groups) {
        List<List<String>> all = List.of(List.of());
        for (OllaLogic.IngredientGroup group : groups) {
            all = all.stream().flatMap(head -> group.acceptedIds().stream()
                    .map(id -> Stream.concat(head.stream(), Stream.of(id)).toList())).toList();
        }
        return all;
    }
}
