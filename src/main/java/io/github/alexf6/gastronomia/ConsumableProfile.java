package io.github.alexf6.gastronomia;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;

/**
 * Perfil declarativo de cada alimento o bebida del mod: nutrición, animación, efectos y curación.
 * Usa proveedores diferidos ({@link Supplier}) para poder probarse en JUnit sin inicializar registros de Minecraft.
 */
public enum ConsumableProfile {

    TINTO(
            2, 0.2F, true,
            1.2F, true, 16, () -> Items.GLASS_BOTTLE, 0.0F, 0.0F,
            c -> 0,
            List.of(
                    new EffectGrant(() -> MobEffects.SPEED, 0, GastronomiaConfig::tintoDurationSeconds),
                    new EffectGrant(() -> MobEffects.HASTE, 0, GastronomiaConfig::tintoDurationSeconds)
            ),
            List.of(() -> MobEffects.BLINDNESS, () -> MobEffects.MINING_FATIGUE, () -> MobEffects.DARKNESS),
            null
    ),

    BANDEJA_PAISA(
            20, 1.0F, false,
            3.2F, false, 16, () -> Items.BOWL, 0.0F, 0.0F,
            c -> 0,
            List.of(
                    new EffectGrant(() -> MobEffects.ABSORPTION, 1, GastronomiaConfig::bandejaPaisaAbsorptionSeconds),
                    new EffectGrant(() -> MobEffects.SLOWNESS, 0, GastronomiaConfig::bandejaPaisaSlownessSeconds)
            ),
            List.of(),
            null
    ),

    EMPANADA(
            6, 0.6F, false,
            1.4F, false, 64, null, 0.0F, 0.0F,
            c -> 0,
            List.of(new EffectGrant(() -> MobEffects.REGENERATION, 1, GastronomiaConfig::empanadaRegenSeconds)),
            List.of(),
            null
    ),

    EMPANADA_AJI(
            7, 0.7F, false,
            1.4F, false, 64, null, 0.0F, 0.0F,
            c -> 0,
            List.of(
                    new EffectGrant(() -> MobEffects.REGENERATION, 1, GastronomiaConfig::empanadaRegenSeconds),
                    new EffectGrant(() -> MobEffects.STRENGTH, 0, GastronomiaConfig::empanadaAjiStrengthSeconds),
                    new EffectGrant(() -> MobEffects.FIRE_RESISTANCE, 0, GastronomiaConfig::empanadaAjiFireResSeconds)
            ),
            List.of(),
            null
    ),

    AGUARDIENTE(
            1, 0.1F, true,
            1.4F, true, 16, () -> Items.GLASS_BOTTLE, 0.0F, 1.0F,
            GastronomiaConfig::aguardienteNauseaSeconds,
            List.of(
                    new EffectGrant(() -> MobEffects.STRENGTH, 1, GastronomiaConfig::aguardienteBuffSeconds),
                    new EffectGrant(() -> MobEffects.RESISTANCE, 0, GastronomiaConfig::aguardienteBuffSeconds),
                    new EffectGrant(() -> MobEffects.NAUSEA, 0, GastronomiaConfig::aguardienteNauseaSeconds)
            ),
            List.of(),
            null
    ),

    CHIRRINCHI(
            1, 0.1F, true,
            1.6F, true, 16, () -> Items.GLASS_BOTTLE, 0.0F, 1.45F,
            GastronomiaConfig::chirrinchiNauseaSeconds,
            List.of(
                    new EffectGrant(() -> MobEffects.STRENGTH, 1, GastronomiaConfig::chirrinchiBuffSeconds),
                    new EffectGrant(() -> MobEffects.RESISTANCE, 1, GastronomiaConfig::chirrinchiBuffSeconds),
                    new EffectGrant(() -> MobEffects.NAUSEA, 0, GastronomiaConfig::chirrinchiNauseaSeconds)
            ),
            List.of(),
            null
    ),

    BON_BON_BUM(
            2, 0.2F, true,
            0.8F, false, 64, null, 1.5F, 0.0F,
            c -> 0,
            List.of(),
            List.of(),
            GastronomiaConfig::bonBonBumHealAmount
    ),

    CHOCORAMO(
            5, 0.5F, true,
            0.8F, false, 16, null, 2.0F, 0.0F,
            c -> 0,
            List.of(),
            List.of(),
            GastronomiaConfig::chocoramoHealAmount
    );

    public record EffectGrant(
            Supplier<Holder<MobEffect>> effect,
            int amplifier,
            ToIntFunction<GastronomiaConfig> seconds
    ) {}

    private final int nutrition;
    private final float saturationModifier;
    private final boolean alwaysEdible;
    private final float consumeSeconds;
    private final boolean drink;
    private final int maxStackSize;
    private final Supplier<Item> remainder;
    private final float cooldownSeconds;
    private final float drunkSwayMultiplier;
    private final ToIntFunction<GastronomiaConfig> nauseaSeconds;
    private final List<EffectGrant> grants;
    private final List<Supplier<Holder<MobEffect>>> removals;
    private final ToDoubleFunction<GastronomiaConfig> healAmount;

    ConsumableProfile(
            int nutrition,
            float saturationModifier,
            boolean alwaysEdible,
            float consumeSeconds,
            boolean drink,
            int maxStackSize,
            Supplier<Item> remainder,
            float cooldownSeconds,
            float drunkSwayMultiplier,
            ToIntFunction<GastronomiaConfig> nauseaSeconds,
            List<EffectGrant> grants,
            List<Supplier<Holder<MobEffect>>> removals,
            ToDoubleFunction<GastronomiaConfig> healAmount
    ) {
        this.nutrition = nutrition;
        this.saturationModifier = saturationModifier;
        this.alwaysEdible = alwaysEdible;
        this.consumeSeconds = consumeSeconds;
        this.drink = drink;
        this.maxStackSize = maxStackSize;
        this.remainder = remainder;
        this.cooldownSeconds = cooldownSeconds;
        this.drunkSwayMultiplier = drunkSwayMultiplier;
        this.nauseaSeconds = nauseaSeconds;
        this.grants = grants;
        this.removals = removals;
        this.healAmount = healAmount;
    }

    public int nutrition() {
        return nutrition;
    }

    public float saturationModifier() {
        return saturationModifier;
    }

    public boolean alwaysEdible() {
        return alwaysEdible;
    }

    public float consumeSeconds() {
        return consumeSeconds;
    }

    public boolean isDrink() {
        return drink;
    }

    public int maxStackSize() {
        return maxStackSize;
    }

    public boolean hasRemainder() {
        return remainder != null;
    }

    public float cooldownSeconds() {
        return cooldownSeconds;
    }

    public float drunkSwayMultiplier() {
        return drunkSwayMultiplier;
    }

    public List<EffectGrant> grants() {
        return grants;
    }

    public List<Supplier<Holder<MobEffect>>> removals() {
        return removals;
    }

    public int nauseaTicks(GastronomiaConfig config) {
        return nauseaSeconds.applyAsInt(config) * 20;
    }

    public float healAmount(GastronomiaConfig config) {
        return healAmount == null ? 0.0F : (float) healAmount.applyAsDouble(config);
    }

    public void applyEffects(LivingEntity entity, GastronomiaConfig config) {
        for (EffectGrant grant : grants) {
            int seconds = grant.seconds().applyAsInt(config);
            if (seconds > 0) {
                entity.addEffect(new MobEffectInstance(grant.effect().get(), seconds * 20, grant.amplifier()));
            }
        }
        for (Supplier<Holder<MobEffect>> removed : removals) {
            entity.removeEffect(removed.get());
        }
        float heal = healAmount(config);
        if (heal > 0.0F) {
            entity.heal(heal);
        }
    }

    public Item.Properties applyTo(Item.Properties props) {
        FoodProperties.Builder food = new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationModifier);
        if (alwaysEdible) {
            food.alwaysEdible();
        }

        Consumable consumable = Consumable.builder()
                .consumeSeconds(consumeSeconds)
                .animation(drink ? ItemUseAnimation.DRINK : ItemUseAnimation.EAT)
                .sound(drink ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT)
                .hasConsumeParticles(!drink)
                .build();

        props = props.stacksTo(maxStackSize).food(food.build(), consumable);
        if (remainder != null) {
            props = props.usingConvertsTo(remainder.get());
        }
        if (cooldownSeconds > 0.0F) {
            props = props.useCooldown(cooldownSeconds);
        }
        return props;
    }
}
