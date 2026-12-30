package io.github.alexf6.gastronomia;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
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

    // Olla de barro y lo que se cocina en ella
    public static final Item OLLA_BARRO = register("olla_barro",
            props -> new BlockItem(ModBlocks.OLLA_BARRO, props.useBlockDescriptionPrefix()));
    public static final Item AGUAPANELA_CALIENTE = registerDish(
            "aguapanela_caliente", 5, 0.65F, ItemUseAnimation.DRINK, 1.2F, Items.GLASS_BOTTLE,
            entity -> {
                entity.setTicksFrozen(0);
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 1800, 0));
            }
    );

    public static final Item CALDO_COSTILLA = registerDish(
            "caldo_costilla", 8, 0.85F, ItemUseAnimation.EAT, 1.5F, Items.BOWL,
            entity -> {
                entity.removeEffect(MobEffects.NAUSEA);
                entity.removeEffect(MobEffects.MINING_FATIGUE);
                entity.heal(4.0F);
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 900, 0));
            }
    );

    public static final Item AJIACO = registerDish(
            "ajiaco", 10, 0.95F, ItemUseAnimation.EAT, 1.5F, Items.BOWL,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 1))
    );

    public static final Item SANCOCHO = registerDish(
            "sancocho", 11, 1.0F, ItemUseAnimation.EAT, 1.5F, Items.BOWL,
            entity -> {
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 900, 0));
            }
    );

    // Frutas tropicales y bebida campesina
    public static final Item MANGO_BICHE = registerDish("mango_biche", 4, 0.5F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> {
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0));
                entity.removeEffect(MobEffects.POISON);
            });
    public static final Item LULO = registerDish("lulo", 4, 0.5F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> {
                entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 240, 0));
                entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + 90));
            });
    public static final Item MARACUYA = registerDish("maracuya", 5, 0.6F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0)));
    public static final Item CAFE_CAMPESINO = registerDish("cafe_campesino", 2, 0.3F, ItemUseAnimation.DRINK, 1.2F, Items.GLASS_BOTTLE,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 900, 0)));

    // Cosechas: varias se siembran tal cual
    public static final Item YUCA = registerBlockItem("yuca", ModBlocks.YUCA_CROP);
    public static final Item MAIZ = registerBlockItem("maiz", ModBlocks.MATA_MAIZ);
    public static final Item SEMILLAS_LULO = registerBlockItem("semillas_lulo", ModBlocks.MATA_LULO);
    public static final Item SEMILLAS_MARACUYA = registerBlockItem("semillas_maracuya", ModBlocks.MATA_MARACUYA);
    public static final Item HIJUELO_PLATANO = registerBlockItem("hijuelo_platano", ModBlocks.MATA_PLATANO);
    public static final Item HOJA_PLATANO = registerSimple("hoja_platano");
    public static final Item MASA_MAIZ = registerSimple("masa_maiz");
    public static final Item MANGO_SAPLING = register("mango_sapling",
            props -> new BlockItem(ModBlocks.MANGO_SAPLING, props.useBlockDescriptionPrefix()));
    public static final Item MANGO_LEAVES = register("mango_leaves",
            props -> new BlockItem(ModBlocks.MANGO_LEAVES, props.useBlockDescriptionPrefix()));
    public static final Item PLATANO = registerDish("platano", 3, 0.3F, ItemUseAnimation.EAT, 1.6F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0)));
    public static final Item MANGO = registerDish("mango", 5, 0.6F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> entity.heal(2.0F));
    public static final Item QUESO = registerDish("queso", 4, 0.6F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> entity.removeEffect(MobEffects.POISON));

    // Fritos, asados y envueltos
    public static final Item MAZORCA_ASADA = registerDish("mazorca_asada", 6, 0.6F, ItemUseAnimation.EAT, 1.6F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 400, 0)));
    public static final Item AREPA = registerDish("arepa", 6, 0.6F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 600, 0)));
    public static final Item AREPA_HUEVO = registerDish("arepa_huevo", 9, 0.8F, ItemUseAnimation.EAT, 1.6F, null,
            entity -> {
                entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 600, 0));
            });
    public static final Item PATACON = registerDish("patacon", 6, 0.7F, ItemUseAnimation.EAT, 1.2F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 400, 0)));
    public static final Item TAMAL = registerDish("tamal", 12, 0.9F, ItemUseAnimation.EAT, 2.4F, null,
            entity -> {
                entity.heal(4.0F);
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1800, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 900, 0));
            });
    public static final Item BUNUELO = registerDish("bunuelo", 5, 0.6F, ItemUseAnimation.EAT, 0.8F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 400, 0)));
    public static final Item PANDEBONO = registerDish("pandebono", 5, 0.7F, ItemUseAnimation.EAT, 0.8F, null,
            entity -> entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0)));

    // Jugos
    public static final Item JUGO_LULO = registerDish("jugo_lulo", 4, 0.5F, ItemUseAnimation.DRINK, 1.2F, Items.GLASS_BOTTLE,
            entity -> {
                entity.setAirSupply(entity.getMaxAirSupply());
                entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 600, 0));
            });
    public static final Item JUGO_MARACUYA = registerDish("jugo_maracuya", 4, 0.5F, ItemUseAnimation.DRINK, 1.2F, Items.GLASS_BOTTLE,
            entity -> {
                entity.removeEffect(MobEffects.NAUSEA);
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 0));
            });
    public static final Item JUGO_MANGO = registerDish("jugo_mango", 5, 0.6F, ItemUseAnimation.DRINK, 1.2F, Items.GLASS_BOTTLE,
            entity -> {
                entity.clearFire();
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300, 0));
            });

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
            CHOCORAMO,
            AGUAPANELA_CALIENTE,
            CALDO_COSTILLA,
            AJIACO,
            SANCOCHO,
            MANGO_BICHE,
            LULO,
            MARACUYA,
            CAFE_CAMPESINO,
            PLATANO,
            MANGO,
            QUESO,
            MAZORCA_ASADA,
            AREPA,
            AREPA_HUEVO,
            PATACON,
            TAMAL,
            BUNUELO,
            PANDEBONO,
            JUGO_LULO,
            JUGO_MARACUYA,
            JUGO_MANGO
    );

    private static final List<Item> INGREDIENT_ITEMS = List.of(
            COFFEE_CHERRY,
            ROASTED_COFFEE_BEANS,
            CHILI_SEEDS,
            CHILI_PEPPER,
            YUCA,
            MAIZ,
            MASA_MAIZ,
            SEMILLAS_LULO,
            SEMILLAS_MARACUYA,
            HIJUELO_PLATANO,
            HOJA_PLATANO,
            MANGO_SAPLING,
            MANGO_LEAVES
    );

    private static final List<Item> ALL_TAB_ITEMS = Stream.of(List.of(OLLA_BARRO), FOOD_TAB_ITEMS, INGREDIENT_ITEMS)
            .flatMap(List::stream)
            .toList();

    private static Item registerSimple(String name) {
        return register(name, Item::new);
    }

    private static Item registerBlockItem(String name, Block block) {
        return register(name, props -> new BlockItem(block, props));
    }

    private static Item registerConsumable(String name, ConsumableProfile profile) {
        return register(name, props -> new GastronomiaConsumableItem(profile, profile.applyTo(props)));
    }

    /** Plato con un efecto fijo. {@code remainder} es el recipiente que devuelve, o {@code null}. */
    private static Item registerDish(
            String name,
            int nutrition,
            float saturation,
            ItemUseAnimation animation,
            float seconds,
            Item remainder,
            Consumer<LivingEntity> effect
    ) {
        return register(name, props -> {
            boolean drink = animation == ItemUseAnimation.DRINK;
            FoodProperties food = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationModifier(saturation)
                    .alwaysEdible()
                    .build();
            Consumable consumable = Consumable.builder()
                    .consumeSeconds(seconds)
                    .animation(animation)
                    .sound(drink ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT)
                    .hasConsumeParticles(!drink)
                    .build();
            Item.Properties configured = props.food(food, consumable);
            if (remainder != null) {
                configured = configured.stacksTo(16).usingConvertsTo(remainder);
            }
            return new DescribedItem(configured, "item.gastronomia." + name + ".desc", effect);
        });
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
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> tab.accept(OLLA_BARRO));
    }

    private ModItems() {}
}
