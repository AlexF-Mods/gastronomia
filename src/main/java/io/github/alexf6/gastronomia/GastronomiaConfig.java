package io.github.alexf6.gastronomia;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración del mod ({@code config/gastronomia.json}). Inmutable: los valores fuera de rango se corrigen
 * al construirla para garantizar límites seguros en efectos, curación y cámara.
 */
public record GastronomiaConfig(
        int tintoDurationSeconds,
        int bandejaPaisaAbsorptionSeconds,
        int bandejaPaisaSlownessSeconds,
        int empanadaRegenSeconds,
        int empanadaAjiStrengthSeconds,
        int empanadaAjiFireResSeconds,
        int aguardienteBuffSeconds,
        int aguardienteNauseaSeconds,
        int chirrinchiBuffSeconds,
        int chirrinchiNauseaSeconds,
        float cameraWobbleIntensity,
        float bonBonBumHealAmount,
        float chocoramoHealAmount,
        int ollaCookTimeTicks
) {

    public static final int MIN_SECONDS = 1;
    public static final int MAX_BUFF_SECONDS = 1200;
    public static final int MAX_DEBUFF_SECONDS = 180;
    public static final float MAX_WOBBLE = 3.0F;
    public static final float MAX_HEAL = 20.0F;

    public static final GastronomiaConfig DEFAULTS = new GastronomiaConfig(
            180,
            120,
            30,
            5,
            25,
            30,
            45,
            15,
            30,
            25,
            1.0F,
            4.0F,
            6.0F,
            160
    );

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public GastronomiaConfig {
        tintoDurationSeconds = Math.clamp(tintoDurationSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        bandejaPaisaAbsorptionSeconds = Math.clamp(bandejaPaisaAbsorptionSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        bandejaPaisaSlownessSeconds = Math.clamp(bandejaPaisaSlownessSeconds, 0, MAX_DEBUFF_SECONDS);
        empanadaRegenSeconds = Math.clamp(empanadaRegenSeconds, MIN_SECONDS, 60);
        empanadaAjiStrengthSeconds = Math.clamp(empanadaAjiStrengthSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        empanadaAjiFireResSeconds = Math.clamp(empanadaAjiFireResSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        aguardienteBuffSeconds = Math.clamp(aguardienteBuffSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        aguardienteNauseaSeconds = Math.clamp(aguardienteNauseaSeconds, 0, MAX_DEBUFF_SECONDS);
        chirrinchiBuffSeconds = Math.clamp(chirrinchiBuffSeconds, MIN_SECONDS, MAX_BUFF_SECONDS);
        chirrinchiNauseaSeconds = Math.clamp(chirrinchiNauseaSeconds, 0, MAX_DEBUFF_SECONDS);
        cameraWobbleIntensity = Math.clamp(cameraWobbleIntensity, 0.0F, MAX_WOBBLE);
        bonBonBumHealAmount = Math.clamp(bonBonBumHealAmount, 0.5F, MAX_HEAL);
        chocoramoHealAmount = Math.clamp(chocoramoHealAmount, 0.5F, MAX_HEAL);
        ollaCookTimeTicks = Math.clamp(ollaCookTimeTicks, 20, 1200);
    }

    /** Se carga una sola vez cuando se solicita por primera vez. */
    public static GastronomiaConfig get() {
        return Holder.INSTANCE;
    }

    /**
     * Lee la configuración desde {@code file}. Si no existe la crea con valores por defecto; si el JSON es
     * inválido conserva el archivo intacto y usa los valores por defecto.
     */
    static GastronomiaConfig load(Path file, Path legacyFile) {
        GastronomiaConfig base = withOllaTicks(legacyOllaTicks(legacyFile));
        if (!Files.exists(file)) {
            write(file, base);
            return base;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            Raw raw = GSON.fromJson(reader, Raw.class);
            return raw == null ? base : raw.toConfig(base.ollaCookTimeTicks);
        } catch (IOException | JsonParseException e) {
            GastronomiaMod.LOGGER.warn("No se pudo leer {}; se usan los valores por defecto.", file, e);
            return base;
        }
    }

    /**
     * La Olla de barro vivía en {@code puebloyparamo}: mientras {@code gastronomia.json} no tenga
     * {@code ollaCookTimeTicks}, se usa el valor que hubiera en {@code puebloyparamo.json}.
     */
    private static int legacyOllaTicks(Path legacyFile) {
        if (Files.exists(legacyFile)) {
            try (Reader reader = Files.newBufferedReader(legacyFile)) {
                Raw raw = GSON.fromJson(reader, Raw.class);
                if (raw != null && raw.ollaCookTimeTicks != null) {
                    return raw.ollaCookTimeTicks;
                }
            } catch (IOException | JsonParseException e) {
                GastronomiaMod.LOGGER.warn("No se pudo leer {}; no se migra ollaCookTimeTicks.", legacyFile, e);
            }
        }
        return DEFAULTS.ollaCookTimeTicks;
    }

    private static GastronomiaConfig withOllaTicks(int ticks) {
        Raw raw = new Raw(DEFAULTS);
        raw.ollaCookTimeTicks = ticks;
        return raw.toConfig(ticks);
    }

    private static void write(Path file, GastronomiaConfig config) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(new Raw(config), writer);
            }
        } catch (IOException e) {
            GastronomiaMod.LOGGER.warn("No se pudo crear {}.", file, e);
        }
    }

    private static final class Holder {
        static final GastronomiaConfig INSTANCE =
                load(FabricLoader.getInstance().getConfigDir().resolve(GastronomiaMod.MOD_ID + ".json"),
                        FabricLoader.getInstance().getConfigDir().resolve("puebloyparamo.json"));
    }

    /** Representación serializable en JSON con valores por defecto para claves faltantes. */
    private static final class Raw {
        int tintoDurationSeconds = DEFAULTS.tintoDurationSeconds;
        int bandejaPaisaAbsorptionSeconds = DEFAULTS.bandejaPaisaAbsorptionSeconds;
        int bandejaPaisaSlownessSeconds = DEFAULTS.bandejaPaisaSlownessSeconds;
        int empanadaRegenSeconds = DEFAULTS.empanadaRegenSeconds;
        int empanadaAjiStrengthSeconds = DEFAULTS.empanadaAjiStrengthSeconds;
        int empanadaAjiFireResSeconds = DEFAULTS.empanadaAjiFireResSeconds;
        int aguardienteBuffSeconds = DEFAULTS.aguardienteBuffSeconds;
        int aguardienteNauseaSeconds = DEFAULTS.aguardienteNauseaSeconds;
        int chirrinchiBuffSeconds = DEFAULTS.chirrinchiBuffSeconds;
        int chirrinchiNauseaSeconds = DEFAULTS.chirrinchiNauseaSeconds;
        float cameraWobbleIntensity = DEFAULTS.cameraWobbleIntensity;
        float bonBonBumHealAmount = DEFAULTS.bonBonBumHealAmount;
        float chocoramoHealAmount = DEFAULTS.chocoramoHealAmount;
        Integer ollaCookTimeTicks;

        Raw() {}

        Raw(GastronomiaConfig config) {
            this.tintoDurationSeconds = config.tintoDurationSeconds;
            this.bandejaPaisaAbsorptionSeconds = config.bandejaPaisaAbsorptionSeconds;
            this.bandejaPaisaSlownessSeconds = config.bandejaPaisaSlownessSeconds;
            this.empanadaRegenSeconds = config.empanadaRegenSeconds;
            this.empanadaAjiStrengthSeconds = config.empanadaAjiStrengthSeconds;
            this.empanadaAjiFireResSeconds = config.empanadaAjiFireResSeconds;
            this.aguardienteBuffSeconds = config.aguardienteBuffSeconds;
            this.aguardienteNauseaSeconds = config.aguardienteNauseaSeconds;
            this.chirrinchiBuffSeconds = config.chirrinchiBuffSeconds;
            this.chirrinchiNauseaSeconds = config.chirrinchiNauseaSeconds;
            this.cameraWobbleIntensity = config.cameraWobbleIntensity;
            this.bonBonBumHealAmount = config.bonBonBumHealAmount;
            this.chocoramoHealAmount = config.chocoramoHealAmount;
            this.ollaCookTimeTicks = config.ollaCookTimeTicks;
        }

        GastronomiaConfig toConfig(int fallbackOllaTicks) {
            return new GastronomiaConfig(
                    tintoDurationSeconds,
                    bandejaPaisaAbsorptionSeconds,
                    bandejaPaisaSlownessSeconds,
                    empanadaRegenSeconds,
                    empanadaAjiStrengthSeconds,
                    empanadaAjiFireResSeconds,
                    aguardienteBuffSeconds,
                    aguardienteNauseaSeconds,
                    chirrinchiBuffSeconds,
                    chirrinchiNauseaSeconds,
                    cameraWobbleIntensity,
                    bonBonBumHealAmount,
                    chocoramoHealAmount,
                    ollaCookTimeTicks != null ? ollaCookTimeTicks : fallbackOllaTicks
            );
        }
    }
}
