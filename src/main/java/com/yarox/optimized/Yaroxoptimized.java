package com.yarox.optimized;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Yaroxoptimized's first practical client-side performance profile.
 *
 * It applies conservative vanilla settings once when a world is entered.
 * This reduces chunk rendering and client-side simulation workload.
 */
public final class Yaroxoptimized implements ClientModInitializer {
    public static final String MOD_ID = "yaroxoptimized";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean profileApplied = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(Yaroxoptimized::applyPerformanceProfile);
        LOGGER.info("Yaroxoptimized loaded. Waiting for a world to apply the performance profile.");
    }

    private static void applyPerformanceProfile(MinecraftClient client) {
        if (client.world == null) {
            profileApplied = false;
            return;
        }

        if (profileApplied || client.options == null) {
            return;
        }

        // Keep user settings if they are already more conservative.
        int viewDistance = client.options.getViewDistance().getValue();
        if (viewDistance > 8) {
            client.options.getViewDistance().setValue(8);
        }

        int simulationDistance = client.options.getSimulationDistance().getValue();
        if (simulationDistance > 5) {
            client.options.getSimulationDistance().setValue(5);
        }

        double entityDistance = client.options.getEntityDistanceScaling().getValue();
        if (entityDistance > 0.75) {
            client.options.getEntityDistanceScaling().setValue(0.75);
        }

        profileApplied = true;
        LOGGER.info("Yaroxoptimized performance profile applied: render distance <= 8, simulation distance <= 5, entity distance <= 75%.");
    }
}
