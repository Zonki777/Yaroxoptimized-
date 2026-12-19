package com.yarox.optimized;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Applies a conservative client video profile when a world is entered.
 * Lower render and simulation distances can reduce work on slower devices.
 */
public final class Yaroxoptimized implements ClientModInitializer {
    public static final String MOD_ID = "yaroxoptimized";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean profileApplied = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> applyPerformanceProfile(client));
        LOGGER.info("Yaroxoptimized loaded. Waiting for a world to apply the performance profile.");
    }

    private static void applyPerformanceProfile(Minecraft client) {
        if (client.level == null) {
            profileApplied = false;
            return;
        }

        if (profileApplied) {
            return;
        }

        int renderDistance = client.options.renderDistance().get();
        if (renderDistance > 8) {
            client.options.renderDistance().set(8);
        }

        int simulationDistance = client.options.simulationDistance().get();
        if (simulationDistance > 5) {
            client.options.simulationDistance().set(5);
        }

        double entityDistance = client.options.entityDistanceScaling().get();
        if (entityDistance > 0.75) {
            client.options.entityDistanceScaling().set(0.75);
        }

        client.options.save();
        profileApplied = true;
        LOGGER.info("Yaroxoptimized performance profile applied.");
    }
}
