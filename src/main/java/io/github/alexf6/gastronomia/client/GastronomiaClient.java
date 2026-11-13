package io.github.alexf6.gastronomia.client;

import io.github.alexf6.gastronomia.GastronomiaConsumableItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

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
        GastronomiaConsumableItem.setDrunkClientCallback(CAMERA_HANDLER::onDrunk);
        ClientTickEvents.START_CLIENT_TICK.register(CAMERA_HANDLER::onClientTick);
    }
}
