package io.github.alexf6.gastronomia;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Formatea los tooltips dinámicos de cada consumible usando los valores actuales de {@link GastronomiaConfig}.
 */
public final class ConsumableTooltipFormatter {

    private static final DecimalFormat HEARTS_FORMAT =
            new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public static void appendTooltip(ConsumableProfile profile, GastronomiaConfig config, Consumer<Component> consumer) {
        List<Component> lines = switch (profile) {
            case TINTO -> List.of(
                    line("tooltip.gastronomia.tinto.1", formatDuration(config.tintoDurationSeconds())),
                    line("tooltip.gastronomia.tinto.2")
            );
            case BANDEJA_PAISA -> List.of(
                    line("tooltip.gastronomia.bandeja_paisa.1", formatDuration(config.bandejaPaisaAbsorptionSeconds())),
                    line("tooltip.gastronomia.bandeja_paisa.2", formatDuration(config.bandejaPaisaSlownessSeconds()))
            );
            case EMPANADA -> List.of(
                    line("tooltip.gastronomia.empanada.1", formatDuration(config.empanadaRegenSeconds()))
            );
            case EMPANADA_AJI -> List.of(
                    line(
                            "tooltip.gastronomia.empanada_aji.1",
                            formatDuration(config.empanadaRegenSeconds()),
                            formatDuration(config.empanadaAjiStrengthSeconds())
                    ),
                    line("tooltip.gastronomia.empanada_aji.2", formatDuration(config.empanadaAjiFireResSeconds()))
            );
            case AGUARDIENTE -> List.of(
                    line("tooltip.gastronomia.aguardiente.1", formatDuration(config.aguardienteBuffSeconds())),
                    line("tooltip.gastronomia.aguardiente.2", formatDuration(config.aguardienteNauseaSeconds()))
            );
            case CHIRRINCHI -> List.of(
                    line("tooltip.gastronomia.chirrinchi.1", formatDuration(config.chirrinchiBuffSeconds())),
                    line("tooltip.gastronomia.chirrinchi.2", formatDuration(config.chirrinchiNauseaSeconds()))
            );
            case BON_BON_BUM -> List.of(
                    line("tooltip.gastronomia.bon_bon_bum.1", formatHearts(config.bonBonBumHealAmount()))
            );
            case CHOCORAMO -> List.of(
                    line("tooltip.gastronomia.chocoramo.1", formatHearts(config.chocoramoHealAmount()))
            );
        };

        for (int i = 0; i < lines.size(); i++) {
            ChatFormatting color = i == 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_AQUA;
            consumer.accept(lines.get(i).copy().withStyle(color));
        }
    }

    static String formatDuration(int totalSeconds) {
        if (totalSeconds <= 0) return "0 s";
        if (totalSeconds >= 60) {
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;
            return seconds == 0 ? minutes + " min" : minutes + "m " + seconds + "s";
        }
        return totalSeconds + " s";
    }

    static String formatHearts(float healthPoints) {
        return HEARTS_FORMAT.format(healthPoints / 2.0F);
    }

    private static Component line(String key, Object... args) {
        return Component.translatable(key, args);
    }

    private ConsumableTooltipFormatter() {}
}
