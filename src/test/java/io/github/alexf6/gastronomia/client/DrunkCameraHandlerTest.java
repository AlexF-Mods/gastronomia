package io.github.alexf6.gastronomia.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DrunkCameraHandlerTest {

    @Test
    void zeroIntensityProducesZeroSway() {
        for (int tick = 0; tick < 100; tick++) {
            assertEquals(0.0F, DrunkCameraHandler.computeYawOffset(tick + 0.5F, 0.0F), 1.0E-6F);
            assertEquals(0.0F, DrunkCameraHandler.computePitchOffset(tick + 0.5F, 0.0F), 1.0E-6F);
        }
    }

    @Test
    void swayRemainsBoundedAcrossFractionalTicks() {
        float maxYaw = 0.0F;
        float maxPitch = 0.0F;
        for (int step = 0; step < 1000; step++) {
            float time = step * 0.25F;
            maxYaw = Math.max(maxYaw, Math.abs(DrunkCameraHandler.computeYawOffset(time, 1.0F)));
            maxPitch = Math.max(maxPitch, Math.abs(DrunkCameraHandler.computePitchOffset(time, 1.0F)));
        }
        assertTrue(maxYaw > 3.0F && maxYaw <= 4.7F);
        assertTrue(maxPitch > 1.5F && maxPitch <= 1.9F);
    }

    @Test
    void drinkingAguardienteDoesNotExtendChirrinchiHeavyMultiplier() {
        DrunkCameraHandler handler = new DrunkCameraHandler();

        handler.recordDrink(100, 1.45F, true);
        handler.recordDrink(200, 1.0F, true);

        assertEquals(1.45F, handler.activeMultiplier());
        assertEquals(200, handler.remainingTicks());

        for (int i = 0; i < 100; i++) {
            handler.tickStep(true);
        }

        // Tras agotarse los 100 ticks del Chirrinchi, cae al multiplicador normal del Aguardiente.
        assertEquals(1.0F, handler.activeMultiplier());
        assertEquals(100, handler.remainingTicks());
    }

    @Test
    void clearingNauseaStopsSwayImmediately() {
        DrunkCameraHandler handler = new DrunkCameraHandler();

        handler.recordDrink(200, 1.0F, true);
        handler.tickStep(true);
        assertEquals(199, handler.remainingTicks());

        handler.tickStep(false);
        assertEquals(0, handler.remainingTicks());
        assertEquals(0.0F, handler.activeMultiplier());
    }
}
