package com.yarox.optimized;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Applies an editable, conservative client video profile.
 *
 * This first 2.0 milestone reduces selected client-side view workloads.
 * It does not change rendering algorithms or guarantee a particular FPS.
 */
public final class Yaroxoptimized implements ClientModInitializer {
    public static final String MOD_ID = "yaroxoptimized";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("yaroxoptimized.properties");

    private static PerformanceConfig config;
    private static boolean profileApplied;

    @Override
    public void onInitializeClient() {
        config = PerformanceConfig.load(CONFIG_PATH);
        ClientTickEvents.END_CLIENT_TICK.register(Yaroxoptimized::onClientTick);
        LOGGER.info("Yaroxoptimized 2.0 initialized. Profile enabled: {}", config.enabled);
        LOGGER.info("Configuration: {}", CONFIG_PATH);
    }

    private static void onClientTick(Minecraft client) {
        if (client.level == null) {
            profileApplied = false;
            return;
        }

        if (profileApplied || !config.enabled) {
            return;
        }

        applyProfile(client);
        profileApplied = true;
    }

    private static void applyProfile(Minecraft client) {
        int oldRenderDistance = client.options.renderDistance().get();
        int newRenderDistance = Math.min(oldRenderDistance, config.maxRenderDistance);
        if (newRenderDistance != oldRenderDistance) {
            client.options.renderDistance().set(newRenderDistance);
        }

        int oldSimulationDistance = client.options.simulationDistance().get();
        int newSimulationDistance = Math.min(oldSimulationDistance, config.maxSimulationDistance);
        if (newSimulationDistance != oldSimulationDistance) {
            client.options.simulationDistance().set(newSimulationDistance);
        }

        double oldEntityDistance = client.options.entityDistanceScaling().get();
        double newEntityDistance = Math.min(oldEntityDistance, config.maxEntityDistance);
        if (newEntityDistance < oldEntityDistance) {
            client.options.entityDistanceScaling().set(newEntityDistance);
        }

        client.options.save();
        LOGGER.info(
                "Applied performance profile: render={} (was {}), simulation={} (was {}), entity distance={} (was {}).",
                newRenderDistance, oldRenderDistance,
                newSimulationDistance, oldSimulationDistance,
                newEntityDistance, oldEntityDistance
        );
    }

    private static final class PerformanceConfig {
        private final boolean enabled;
        private final int maxRenderDistance;
        private final int maxSimulationDistance;
        private final double maxEntityDistance;

        private PerformanceConfig(boolean enabled, int render, int simulation, double entity) {
            this.enabled = enabled;
            this.maxRenderDistance = clamp(render, 2, 32);
            this.maxSimulationDistance = clamp(simulation, 2, 32);
            this.maxEntityDistance = Math.max(0.25, Math.min(1.0, entity));
        }

        private static PerformanceConfig load(Path path) {
            Properties properties = new Properties();
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    properties.load(reader);
                } catch (IOException exception) {
                    LOGGER.warn("Could not read config; using safe defaults.", exception);
                }
            } else {
                try {
                    Files.createDirectories(path.getParent());
                    properties.setProperty("enabled", "true");
                    properties.setProperty("maxRenderDistance", "8");
                    properties.setProperty("maxSimulationDistance", "5");
                    properties.setProperty("maxEntityDistance", "0.75");
                    try (Writer writer = Files.newBufferedWriter(path)) {
                        properties.store(writer, "Yaroxoptimized 2.0 client performance profile");
                    }
                } catch (IOException exception) {
                    LOGGER.warn("Could not create config file; using safe defaults.", exception);
                }
            }

            return new PerformanceConfig(
                    Boolean.parseBoolean(properties.getProperty("enabled", "true")),
                    parseInt(properties, "maxRenderDistance", 8),
                    parseInt(properties, "maxSimulationDistance", 5),
                    parseDouble(properties, "maxEntityDistance", 0.75)
            );
        }

        private static int parseInt(Properties properties, String key, int fallback) {
            try {
                return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
            } catch (RuntimeException exception) {
                LOGGER.warn("Invalid integer for {}; using {}.", key, fallback);
                return fallback;
            }
        }

        private static double parseDouble(Properties properties, String key, double fallback) {
            try {
                return Double.parseDouble(properties.getProperty(key, Double.toString(fallback)).trim());
            } catch (RuntimeException exception) {
                LOGGER.warn("Invalid number for {}; using {}.", key, fallback);
                return fallback;
            }
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}
