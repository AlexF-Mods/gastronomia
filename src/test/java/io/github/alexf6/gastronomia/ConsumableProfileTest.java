package io.github.alexf6.gastronomia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class ConsumableProfileTest {

    @Test
    void tintoIsFastAlwaysEdibleDrinkWithTwoBuffsAndThreeRemovals() {
        GastronomiaConfig config = GastronomiaConfig.DEFAULTS;

        assertTrue(ConsumableProfile.TINTO.isDrink());
        assertTrue(ConsumableProfile.TINTO.alwaysEdible());
        assertTrue(ConsumableProfile.TINTO.hasRemainder());
        assertEquals(1.2F, ConsumableProfile.TINTO.consumeSeconds());
        assertEquals(2, ConsumableProfile.TINTO.grants().size());
        assertEquals(3, ConsumableProfile.TINTO.removals().size());
        assertEquals(180, ConsumableProfile.TINTO.grants().get(0).seconds().applyAsInt(config));
        assertEquals(0.0F, ConsumableProfile.TINTO.healAmount(config));
    }

    @Test
    void bandejaPaisaFillsFullHungerTakesDoubleTimeAndAppliesMalDelPuerco() {
        GastronomiaConfig config = GastronomiaConfig.DEFAULTS;

        assertFalse(ConsumableProfile.BANDEJA_PAISA.isDrink());
        assertFalse(ConsumableProfile.BANDEJA_PAISA.alwaysEdible());
        assertTrue(ConsumableProfile.BANDEJA_PAISA.hasRemainder());
        assertEquals(20, ConsumableProfile.BANDEJA_PAISA.nutrition());
        assertEquals(1.0F, ConsumableProfile.BANDEJA_PAISA.saturationModifier());
        assertEquals(3.2F, ConsumableProfile.BANDEJA_PAISA.consumeSeconds());
        assertEquals(2, ConsumableProfile.BANDEJA_PAISA.grants().size());
        assertEquals(1, ConsumableProfile.BANDEJA_PAISA.grants().get(0).amplifier()); // Absorption II
        assertEquals(120, ConsumableProfile.BANDEJA_PAISA.grants().get(0).seconds().applyAsInt(config));
        assertEquals(0, ConsumableProfile.BANDEJA_PAISA.grants().get(1).amplifier()); // Slowness I
        assertEquals(30, ConsumableProfile.BANDEJA_PAISA.grants().get(1).seconds().applyAsInt(config));
    }

    @Test
    void empanadasFollowSpec() {
        GastronomiaConfig config = GastronomiaConfig.DEFAULTS;

        assertFalse(ConsumableProfile.EMPANADA.alwaysEdible());
        assertEquals(1, ConsumableProfile.EMPANADA.grants().size());
        assertEquals(1, ConsumableProfile.EMPANADA.grants().get(0).amplifier()); // Regeneration II
        assertEquals(5, ConsumableProfile.EMPANADA.grants().get(0).seconds().applyAsInt(config));

        assertFalse(ConsumableProfile.EMPANADA_AJI.alwaysEdible());
        assertEquals(3, ConsumableProfile.EMPANADA_AJI.grants().size());
        assertEquals(25, ConsumableProfile.EMPANADA_AJI.grants().get(1).seconds().applyAsInt(config));
        assertEquals(30, ConsumableProfile.EMPANADA_AJI.grants().get(2).seconds().applyAsInt(config));
    }

    @Test
    void alcoholicDrinksReturnBottleAndScaleNauseaTicks() {
        GastronomiaConfig config = GastronomiaConfig.DEFAULTS;

        assertTrue(ConsumableProfile.AGUARDIENTE.isDrink());
        assertTrue(ConsumableProfile.AGUARDIENTE.hasRemainder());
        assertEquals(15 * 20, ConsumableProfile.AGUARDIENTE.nauseaTicks(config));
        assertEquals(1.0F, ConsumableProfile.AGUARDIENTE.drunkSwayMultiplier());
        assertEquals(0, ConsumableProfile.AGUARDIENTE.grants().get(1).amplifier()); // Resistance I

        assertTrue(ConsumableProfile.CHIRRINCHI.isDrink());
        assertTrue(ConsumableProfile.CHIRRINCHI.hasRemainder());
        assertEquals(25 * 20, ConsumableProfile.CHIRRINCHI.nauseaTicks(config));
        assertEquals(1.45F, ConsumableProfile.CHIRRINCHI.drunkSwayMultiplier());
        assertEquals(1, ConsumableProfile.CHIRRINCHI.grants().get(1).amplifier()); // Resistance II
    }

    @Test
    void combatSweetsAreFastAlwaysEdibleWithCooldownAndHealing() {
        GastronomiaConfig config = GastronomiaConfig.DEFAULTS;

        assertEquals(0.8F, ConsumableProfile.BON_BON_BUM.consumeSeconds());
        assertTrue(ConsumableProfile.BON_BON_BUM.alwaysEdible());
        assertEquals(64, ConsumableProfile.BON_BON_BUM.maxStackSize());
        assertEquals(1.5F, ConsumableProfile.BON_BON_BUM.cooldownSeconds());
        assertEquals(4.0F, ConsumableProfile.BON_BON_BUM.healAmount(config));

        assertEquals(0.8F, ConsumableProfile.CHOCORAMO.consumeSeconds());
        assertTrue(ConsumableProfile.CHOCORAMO.alwaysEdible());
        assertEquals(16, ConsumableProfile.CHOCORAMO.maxStackSize());
        assertEquals(2.0F, ConsumableProfile.CHOCORAMO.cooldownSeconds());
        assertEquals(6.0F, ConsumableProfile.CHOCORAMO.healAmount(config));
    }

    @Test
    void tooltipFormatterFormatsDurationsHeartsAndLinesDynamically() {
        assertEquals("45 s", ConsumableTooltipFormatter.formatDuration(45));
        assertEquals("3 min", ConsumableTooltipFormatter.formatDuration(180));
        assertEquals("1m 30s", ConsumableTooltipFormatter.formatDuration(90));
        assertEquals("2", ConsumableTooltipFormatter.formatHearts(4.0F));
        assertEquals("2.5", ConsumableTooltipFormatter.formatHearts(5.0F));

        GastronomiaConfig custom = new GastronomiaConfig(
                240, 120, 45, 5, 25, 30, 45, 15, 30, 25, 1.0F, 5.0F, 6.0F, 160
        );
        List<Component> tintoLines = new ArrayList<>();
        ConsumableTooltipFormatter.appendTooltip(ConsumableProfile.TINTO, custom, tintoLines::add);
        assertEquals(2, tintoLines.size());

        List<Component> candyLines = new ArrayList<>();
        ConsumableTooltipFormatter.appendTooltip(ConsumableProfile.BON_BON_BUM, custom, candyLines::add);
        assertEquals(1, candyLines.size());
    }
}
