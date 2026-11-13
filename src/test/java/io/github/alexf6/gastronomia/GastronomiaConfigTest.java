package io.github.alexf6.gastronomia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GastronomiaConfigTest {

    @TempDir
    Path dir;

    @Test
    void outOfRangeValuesAreClamped() {
        GastronomiaConfig config = new GastronomiaConfig(
                99999,
                0,
                9999,
                -5,
                9999,
                0,
                9999,
                -10,
                0,
                9999,
                50.0F,
                0.0F,
                999.0F
        );

        assertEquals(GastronomiaConfig.MAX_BUFF_SECONDS, config.tintoDurationSeconds());
        assertEquals(GastronomiaConfig.MIN_SECONDS, config.bandejaPaisaAbsorptionSeconds());
        assertEquals(GastronomiaConfig.MAX_DEBUFF_SECONDS, config.bandejaPaisaSlownessSeconds());
        assertEquals(GastronomiaConfig.MIN_SECONDS, config.empanadaRegenSeconds());
        assertEquals(GastronomiaConfig.MAX_BUFF_SECONDS, config.empanadaAjiStrengthSeconds());
        assertEquals(GastronomiaConfig.MIN_SECONDS, config.empanadaAjiFireResSeconds());
        assertEquals(GastronomiaConfig.MAX_BUFF_SECONDS, config.aguardienteBuffSeconds());
        assertEquals(0, config.aguardienteNauseaSeconds());
        assertEquals(GastronomiaConfig.MIN_SECONDS, config.chirrinchiBuffSeconds());
        assertEquals(GastronomiaConfig.MAX_DEBUFF_SECONDS, config.chirrinchiNauseaSeconds());
        assertEquals(GastronomiaConfig.MAX_WOBBLE, config.cameraWobbleIntensity());
        assertEquals(0.5F, config.bonBonBumHealAmount());
        assertEquals(GastronomiaConfig.MAX_HEAL, config.chocoramoHealAmount());
    }

    @Test
    void missingFileIsCreatedWithDefaults() {
        Path file = dir.resolve("gastronomia.json");

        assertEquals(GastronomiaConfig.DEFAULTS, GastronomiaConfig.load(file));
        assertTrue(Files.exists(file));
        assertEquals(GastronomiaConfig.DEFAULTS, GastronomiaConfig.load(file));
    }

    @Test
    void missingKeysKeepTheirDefaults() throws IOException {
        Path file = dir.resolve("gastronomia.json");
        Files.writeString(file, "{ \"tintoDurationSeconds\": 240, \"cameraWobbleIntensity\": 0.5 }");

        GastronomiaConfig config = GastronomiaConfig.load(file);

        assertEquals(240, config.tintoDurationSeconds());
        assertEquals(0.5F, config.cameraWobbleIntensity());
        assertEquals(GastronomiaConfig.DEFAULTS.bandejaPaisaSlownessSeconds(), config.bandejaPaisaSlownessSeconds());
        assertEquals(GastronomiaConfig.DEFAULTS.chocoramoHealAmount(), config.chocoramoHealAmount());
    }

    @Test
    void brokenFileFallsBackToDefaultsAndIsLeftUntouched() throws IOException {
        Path file = dir.resolve("gastronomia.json");
        Files.writeString(file, "{ esto no es json");

        assertEquals(GastronomiaConfig.DEFAULTS, GastronomiaConfig.load(file));
        assertEquals("{ esto no es json", Files.readString(file));
    }
}
