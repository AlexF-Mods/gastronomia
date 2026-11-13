package io.github.alexf6.gastronomia.mixin;

import io.github.alexf6.gastronomia.client.GastronomiaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Aplica el desplazamiento visual de cámara por frame cuando el jugador local tiene embriaguez activa,
 * sin modificar la rotación real de su entidad.
 */
@Mixin(Camera.class)
public abstract class CameraSwayMixin {

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float gastronomia$applyDrunkYaw(float yRot) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = (Camera) (Object) this;
        if (mc.player == null || camera.getEntity() != mc.player) {
            return yRot;
        }
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return yRot + GastronomiaClient.cameraHandler().currentYawOffset(partialTick);
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float gastronomia$applyDrunkPitch(float xRot) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = (Camera) (Object) this;
        if (mc.player == null || camera.getEntity() != mc.player) {
            return xRot;
        }
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return Math.clamp(xRot + GastronomiaClient.cameraHandler().currentPitchOffset(partialTick), -90.0F, 90.0F);
    }
}
