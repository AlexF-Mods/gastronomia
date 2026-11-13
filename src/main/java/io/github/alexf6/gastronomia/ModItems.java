package io.github.alexf6.gastronomia;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Registro de todos los ingredientes, semillas y consumibles del mod, junto con sus pestañas creativas.
 */
public final class ModItems {

    // Ingredientes y semillas de cultivos
    public static final Item COFFEE_CHERRY = registerBlockItem("coffee_cherry", ModBlocks.COFFEE_CROP);
    public static final Item ROASTED_COFFEE_BEANS = registerSimple("roasted_coffee_beans");
    public static final Item CHILI_SEEDS = registerBlockItem("chili_seeds", ModBlocks.CHILI_CROP);
    public static final Item CHILI_PEPPER = registerSimple("chili_pepper");

    // Consumibles gastronómicos
    public static final Item TINTO = registerConsumable("tinto", ConsumableProfile.TINTO);
    public static final Item BANDEJA_PAISA = registerConsumable("bandeja_paisa", ConsumableProfile.BANDEJA_PAISA);
    public static final Item EMPANADA = registerConsumable("empanada", ConsumableProfile.EMPANADA);
    public static final Item EMPANADA_AJI = registerConsumable("empanada_aji", ConsumableProfile.EMPANADA_AJI);
    public static final Item AGUARDIENTE = registerConsumable("aguardiente", ConsumableProfile.AGUARDIENTE);
    public static final Item CHIRRINCHI = registerConsumable("chirrinchi", ConsumableProfile.CHIRRINCHI);
    public static final Item BON_BON_BUM = registerConsumable("bon_bon_bum", ConsumableProfile.BON_BON_BUM);
    public static final Item CHOCORAMO = registerConsumable("chocoramo", ConsumableProfile.CHOCORAMO);

    public static final ResourceKey<CreativeModeTab> GASTRONOMIA_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            GastronomiaMod.id("gastronomia")
    );

    private static final List<Item> FOOD_TAB_ITEMS = List.of(
            TINTO,
            BANDEJA_PAISA,
            EMPANADA,
            EMPANADA_AJI,
            AGUARDIENTE,
            CHIRRINCHI,
            BON_BON_BUM,
            CHOCORAMO
    );

    private static final List<Item> INGREDIENT_ITEMS = List.of(
            COFFEE_CHERRY,
            ROASTED_COFFEE_BEANS,
            CHILI_SEEDS,
            CHILI_PEPPER
    );

    private static final List<Item> ALL_TAB_ITEMS = Stream.concat(
            FOOD_TAB_ITEMS.stream(),
            INGREDIENT_ITEMS.stream()
    ).toList();

    private static Item registerSimple(String name) {
        return register(name, Item::new);
    }

    private static Item registerBlockItem(String name, Block block) {
        return register(name, props -> new BlockItem(block, props));
    }

    private static Item registerConsumable(String name, ConsumableProfile profile) {
        return register(name, props -> new GastronomiaConsumableItem(profile, profile.applyTo(props)));
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, GastronomiaMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                GASTRONOMIA_TAB_KEY,
                FabricCreativeModeTab.builder()
                        .icon(() -> new ItemStack(BANDEJA_PAISA))
                        .title(Component.translatable("itemGroup.gastronomia.gastronomia"))
                        .displayItems((params, output) -> ALL_TAB_ITEMS.forEach(output::accept))
                        .build()
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
                .register(tab -> FOOD_TAB_ITEMS.forEach(tab::accept));
    }

    private ModItems() {}
}
