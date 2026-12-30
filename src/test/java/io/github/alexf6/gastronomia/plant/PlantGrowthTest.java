package io.github.alexf6.gastronomia.plant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlantGrowthTest {

    @Test
    void needsRoomOnlyToBecomeOrStayTall() {
        assertTrue(PlantGrowth.canGrow(0, false));
        assertFalse(PlantGrowth.canGrow(1, false));
        assertTrue(PlantGrowth.canGrow(1, true));
        assertTrue(PlantGrowth.canGrow(PlantGrowth.PICKED, true));
        assertFalse(PlantGrowth.canGrow(PlantGrowth.RIPE, true));
    }

    @Test
    void aPickedPlantIsStillTall() {
        assertFalse(PlantGrowth.isTall(1));
        assertTrue(PlantGrowth.isTall(PlantGrowth.PICKED));
        assertEquals(PlantGrowth.RIPE, PlantGrowth.PICKED + 1);
    }

    @Test
    void wetFarmlandIsFaster() {
        assertTrue(PlantGrowth.odds(true) < PlantGrowth.odds(false));
    }
}
