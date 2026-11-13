package io.github.alexf6.gastronomia.client;

import io.github.alexf6.gastronomia.GastronomiaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Calcula un desplazamiento visual suave de cámara por frame tras tomar aguardiente o chirrinchi,
 * sin alterar la puntería real del jugador ni extender multiplicadores más fuertes indebidamente.
 */
public final class DrunkCameraHandler {

    private static final int EFFECT_SYNC_GRACE_TICKS = 15;
    private static final float HEAVY_THRESHOLD = 1.1F;

    private int baseTicks;
    private int heavyTicks;
    private float baseMultiplier;
    private float heavyMultiplier;
    private int elapsedTicks;
    private int graceTicks;
    private boolean seenNausea;

    public void onDrunk(LivingEntity entity, int nauseaTicks, float multiplier) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null || entity != localPlayer) return;
        recordDrink(nauseaTicks, multiplier, localPlayer.hasEffect(MobEffects.NAUSEA));
    }

    void recordDrink(int nauseaTicks, float multiplier, boolean alreadyHasNausea) {
        if (nauseaTicks <= 0 || multiplier <= 0.0F) return;

        if (multiplier > HEAVY_THRESHOLD) {
            heavyTicks = Math.max(heavyTicks, nauseaTicks);
            heavyMultiplier = Math.max(heavyMultiplier, multiplier);
        } else {
            baseTicks = Math.max(baseTicks, nauseaTicks);
            baseMultiplier = Math.max(baseMultiplier, multiplier);
        }
        graceTicks = EFFECT_SYNC_GRACE_TICKS;
        seenNausea = alreadyHasNausea;
    }

    public void onClientTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || remainingTicks() <= 0) {
            reset();
            return;
        }
        if (client.isPaused()) return;

        tickStep(player.hasEffect(MobEffects.NAUSEA));
    }

    void tickStep(boolean hasNausea) {
        if (remainingTicks() <= 0) {
            reset();
            return;
        }
        if (hasNausea) {
            seenNausea = true;
        } else if (seenNausea || graceTicks <= 0) {
            // Si el jugador se curó la náusea (por ejemplo, con leche), el tambaleo se detiene de inmediato.
            reset();
            return;
        } else {
            graceTicks--;
        }

        elapsedTicks++;
        if (heavyTicks > 0) heavyTicks--;
        if (baseTicks > 0) baseTicks--;
        if (remainingTicks() <= 0) {
            reset();
        }
    }

    public float currentYawOffset(float partialTick) {
        return computeYawOffset(elapsedTicks + partialTick, currentEffectiveIntensity(GastronomiaConfig.get()));
    }

    public float currentPitchOffset(float partialTick) {
        return computePitchOffset(elapsedTicks + partialTick, currentEffectiveIntensity(GastronomiaConfig.get()));
    }

    float currentEffectiveIntensity(GastronomiaConfig config) {
        int remaining = remainingTicks();
        if (remaining <= 0) return 0.0F;
        float multiplier = activeMultiplier();
        if (multiplier <= 0.0F) return 0.0F;
        float fade = Math.min(1.0F, remaining / 40.0F);
        return config.cameraWobbleIntensity() * multiplier * fade;
    }

    float activeMultiplier() {
        if (heavyTicks > 0) return heavyMultiplier;
        if (baseTicks > 0) return baseMultiplier;
        return 0.0F;
    }

    int remainingTicks() {
        return Math.max(heavyTicks, baseTicks);
    }

    static float computeYawOffset(float timeTicks, float effectiveIntensity) {
        return (float) (Math.sin(timeTicks * 0.14) * 3.2 + Math.cos(timeTicks * 0.06) * 1.4) * effectiveIntensity;
    }

    static float computePitchOffset(float timeTicks, float effectiveIntensity) {
        return (float) (Math.cos(timeTicks * 0.11) * 1.8) * effectiveIntensity;
    }

    private void reset() {
        baseTicks = 0;
        heavyTicks = 0;
        baseMultiplier = 0.0F;
        heavyMultiplier = 0.0F;
        elapsedTicks = 0;
        graceTicks = 0;
        seenNausea = false;
    }
}
