package com.yarox.optimized.legacy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/** Compatibility implementation for Fabric on Minecraft 1.21.1. */
public final class YaroxoptimizedLegacy implements ClientModInitializer {
    private boolean profileApplied;
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) { profileApplied = false; return; }
            if (!profileApplied) { applyProfile(client); profileApplied = true; }
        });
    }
    private static void applyProfile(Minecraft client) {
        int render = client.options.renderDistance().get();
        if (render > 6) client.options.renderDistance().set(6);
        int simulation = client.options.simulationDistance().get();
        if (simulation > 4) client.options.simulationDistance().set(4);
        double entityDistance = client.options.entityDistanceScaling().get();
        if (entityDistance > 0.5) client.options.entityDistanceScaling().set(0.5);
        client.options.save();
    }
}
