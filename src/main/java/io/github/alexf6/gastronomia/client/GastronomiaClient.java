package io.github.alexf6.gastronomia.client;

import io.github.alexf6.gastronomia.GastronomiaConsumableItem;
import io.github.alexf6.gastronomia.ModOlla;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * Inicializador de cliente del mod Gastronomía.
 */
public class GastronomiaClient implements ClientModInitializer {

    private static final DrunkCameraHandler CAMERA_HANDLER = new DrunkCameraHandler();

    public static DrunkCameraHandler cameraHandler() {
        return CAMERA_HANDLER;
    }

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModOlla.MENU, ClayPotScreen::new);
        GastronomiaConsumableItem.setDrunkClientCallback(CAMERA_HANDLER::onDrunk);
        ClientTickEvents.START_CLIENT_TICK.register(CAMERA_HANDLER::onClientTick);
    }
}
