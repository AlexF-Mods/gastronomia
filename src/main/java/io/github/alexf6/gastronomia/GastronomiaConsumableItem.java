package io.github.alexf6.gastronomia;

import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Ítem consumible parametrizado por {@link ConsumableProfile}. Ejecuta los efectos en el servidor,
 * aplica curación instantánea y notifica al cliente si corresponde iniciar el tambaleo de cámara.
 */
public class GastronomiaConsumableItem extends Item {

    @FunctionalInterface
    public interface DrunkClientCallback {
        void onDrunk(LivingEntity entity, int nauseaTicks, float swayMultiplier);
    }

    private static DrunkClientCallback drunkClientCallback = (entity, ticks, multiplier) -> {};

    private final ConsumableProfile profile;

    public GastronomiaConsumableItem(ConsumableProfile profile, Properties properties) {
        super(properties);
        this.profile = profile;
    }

    public static void setDrunkClientCallback(DrunkClientCallback callback) {
        drunkClientCallback = callback != null ? callback : (entity, ticks, multiplier) -> {};
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        GastronomiaConfig config = GastronomiaConfig.get();

        if (!level.isClientSide()) {
            profile.applyEffects(entity, config);
        } else if (profile.drunkSwayMultiplier() > 0.0F) {
            drunkClientCallback.onDrunk(entity, profile.nauseaTicks(config), profile.drunkSwayMultiplier());
        }

        return result;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> consumer,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, display, consumer, flag);
        ConsumableTooltipFormatter.appendTooltip(profile, GastronomiaConfig.get(), consumer);
    }
}
