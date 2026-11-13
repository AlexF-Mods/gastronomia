package io.github.alexf6.gastronomia;

import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Añade semillas de ají y cerezas de café a hierba silvestre y cofres de aldeas.
 */
public final class ModLootModifiers {

    private static final ResourceKey<LootTable> SHORT_GRASS = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("minecraft", "blocks/short_grass")
    );
    private static final ResourceKey<LootTable> TALL_GRASS = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("minecraft", "blocks/tall_grass")
    );

    private static final Set<ResourceKey<LootTable>> VILLAGE_CHESTS = Set.of(
            BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
            BuiltInLootTables.VILLAGE_SAVANNA_HOUSE,
            BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
            BuiltInLootTables.VILLAGE_DESERT_HOUSE,
            BuiltInLootTables.VILLAGE_SNOWY_HOUSE
    );

    public static void init() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) return;

            if (SHORT_GRASS.equals(key) || TALL_GRASS.equals(key)) {
                addDrop(tableBuilder, ModItems.CHILI_SEEDS, 0.04F, 1.0F, 1.0F);
                addDrop(tableBuilder, ModItems.COFFEE_CHERRY, 0.025F, 1.0F, 1.0F);
            } else if (VILLAGE_CHESTS.contains(key)) {
                addDrop(tableBuilder, ModItems.CHILI_SEEDS, 0.35F, 1.0F, 3.0F);
                addDrop(tableBuilder, ModItems.COFFEE_CHERRY, 0.35F, 1.0F, 3.0F);
            }
        });
    }

    private static void addDrop(
            LootTable.Builder tableBuilder,
            ItemLike item,
            float chance,
            float minCount,
            float maxCount
    ) {
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minCount, maxCount))));
        tableBuilder.pool(pool);
    }

    private ModLootModifiers() {}
}
