package com.yarox.optimized;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Conservative client settings profile, optional entity-distance culling,
 * and a low-overhead client tick-time monitor.
 */
public final class Yaroxoptimized implements ClientModInitializer {
    public static final String MOD_ID = "yaroxoptimized";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("yaroxoptimized.properties");

    private static final long[] TICK_SAMPLES = new long[100];
    private static int sampleIndex;
    private static int sampleCount;
    private static long tickStartNanos;
    private static long lastReportNanos;
    private static PerformanceConfig config;
    private static boolean profileApplied;
    private static int profileRenderDistanceCap = 6;
    private static long lastAdaptiveCheckNanos;
    private static boolean adaptiveOptionsDirty;
    private static long distanceCullCount;
    private static long occlusionCheckCount;
    private static long occlusionCullCount;

    @Override
    public void onInitializeClient() {
        config = PerformanceConfig.load(CONFIG_PATH);
        ClientTickEvents.START_CLIENT_TICK.register(client -> tickStartNanos = System.nanoTime());
        ClientTickEvents.END_CLIENT_TICK.register(Yaroxoptimized::onClientTick);
        LOGGER.info("Yaroxoptimized 2.0 initialized. Profile enabled: {}", config.enabled);
        LOGGER.info("Configuration: {}", CONFIG_PATH);
    }

    /**
     * Called by the renderer mixin. Applies the configurable entity-distance
     * limit and, when enabled, conservative block-visibility checks.
     */
    public static boolean shouldCullEntity(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (config == null || !config.enabled || config.maxEntityRenderDistance <= 0
                || entity == null || entity == Minecraft.getInstance().player) {
            return false;
        }

        double dx = entity.getX() - cameraX;
        double dy = entity.getY() - cameraY;
        double dz = entity.getZ() - cameraZ;
        double maxDistance = config.maxEntityRenderDistance;
        if (dx * dx + dy * dy + dz * dz > maxDistance * maxDistance) {
            distanceCullCount++;
            return true;
        }

        if (!config.enableEntityOcclusionCulling) {
            return false;
        }

        occlusionCheckCount++;
        boolean occluded = EntityOcclusionCuller.isOccluded(entity, cameraX, cameraY, cameraZ,
                entity.level().getGameTime(), config.maxOcclusionChecksPerTick);
        if (occluded) {
            occlusionCullCount++;
        }
        return occluded;
    }

    private static void onClientTick(Minecraft client) {
        recordTickTime();

        if (client.level == null) {
            if (adaptiveOptionsDirty) {
                client.options.save();
                adaptiveOptionsDirty = false;
            }
            profileApplied = false;
            EntityOcclusionCuller.clear();
            return;
        }

        if (!profileApplied && config.enabled) {
            applyProfile(client);
            profileApplied = true;
        }
        if (config.enabled && config.adaptiveRenderDistance) {
            updateAdaptiveRenderDistance(client);
        }
    }

    private static void recordTickTime() {
        if (!config.logPerformanceStats || tickStartNanos == 0L) {
            return;
        }

        long elapsed = System.nanoTime() - tickStartNanos;
        if (elapsed <= 0L) {
            return;
        }

        TICK_SAMPLES[sampleIndex] = elapsed;
        sampleIndex = (sampleIndex + 1) % TICK_SAMPLES.length;
        if (sampleCount < TICK_SAMPLES.length) {
            sampleCount++;
        }

        long now = System.nanoTime();
        if (lastReportNanos == 0L) {
            lastReportNanos = now;
        } else if (now - lastReportNanos >= 5_000_000_000L && sampleCount > 0) {
            long total = 0L;
            long max = 0L;
            for (int i = 0; i < sampleCount; i++) {
                long value = TICK_SAMPLES[i];
                total += value;
                max = Math.max(max, value);
            }
            double averageMs = total / (double) sampleCount / 1_000_000.0;
            double maxMs = max / 1_000_000.0;
            Minecraft client = Minecraft.getInstance();
            double frameTimeMs = client.getFrameTimeNs() / 1_000_000.0;
            LOGGER.info("Performance monitor: FPS={}, frame={} ms, client tick avg={} ms, max={} ms ({} samples); culled distance={}, occlusion checks={}, occlusion culled={}",
                    client.getFps(),
                    String.format(java.util.Locale.ROOT, "%.2f", frameTimeMs),
                    String.format(java.util.Locale.ROOT, "%.2f", averageMs),
                    String.format(java.util.Locale.ROOT, "%.2f", maxMs),
                    sampleCount,
                    distanceCullCount,
                    occlusionCheckCount,
                    occlusionCullCount);
            distanceCullCount = 0L;
            occlusionCheckCount = 0L;
            occlusionCullCount = 0L;
            lastReportNanos = now;
        }
    }

    /**
     * Optional FPS-aware render-distance controller. It only changes render
     * distance within the user's original setting and configured bounds.
     * Hysteresis prevents rapid oscillation when FPS sits near the target.
     */
    private static void updateAdaptiveRenderDistance(Minecraft client) {
        long now = System.nanoTime();
        if (now - lastAdaptiveCheckNanos < 2_000_000_000L) {
            return;
        }
        lastAdaptiveCheckNanos = now;

        int fps = client.getFps();
        if (fps <= 0) {
            return;
        }

        int current = client.options.renderDistance().get();
        int desired = current;
        if (fps < config.targetFps - 8 && current > config.minRenderDistance) {
            desired = current - 1;
        } else if (fps > config.targetFps + 12 && current < profileRenderDistanceCap) {
            desired = current + 1;
        }

        int effectiveMinimum = Math.min(config.minRenderDistance, profileRenderDistanceCap);
        desired = Math.max(effectiveMinimum, Math.min(profileRenderDistanceCap, desired));
        if (desired != current) {
            client.options.renderDistance().set(desired);
            adaptiveOptionsDirty = true;
            LOGGER.info("Adaptive render distance: FPS={} target={} distance {}->{}",
                    fps, config.targetFps, current, desired);
        }
    }

    private static void applyProfile(Minecraft client) {
        int oldRenderDistance = client.options.renderDistance().get();
        int newRenderDistance = Math.min(oldRenderDistance, config.maxRenderDistance);
        profileRenderDistanceCap = newRenderDistance;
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
        LOGGER.info("Applied profile: render {}->{}, simulation {}->{}, entity distance {}->{}",
                oldRenderDistance, newRenderDistance,
                oldSimulationDistance, newSimulationDistance,
                oldEntityDistance, newEntityDistance);
    }

    private static final class PerformanceConfig {
        private final boolean enabled;
        private final boolean logPerformanceStats;
        private final int maxRenderDistance;
        private final int maxSimulationDistance;
        private final double maxEntityDistance;
        private final int maxEntityRenderDistance;
        private final boolean enableEntityOcclusionCulling;
        private final int maxOcclusionChecksPerTick;
        private final boolean adaptiveRenderDistance;
        private final int minRenderDistance;
        private final int targetFps;

        private PerformanceConfig(boolean enabled, boolean logStats, int render,
                                  int simulation, double entity, int entityRenderDistance,
                                  boolean enableEntityOcclusionCulling, int maxOcclusionChecksPerTick,
                                  boolean adaptiveRenderDistance, int minRenderDistance, int targetFps) {
            this.enabled = enabled;
            this.logPerformanceStats = logStats;
            this.maxRenderDistance = clamp(render, 2, 32);
            this.maxSimulationDistance = clamp(simulation, 2, 32);
            this.maxEntityDistance = Double.isFinite(entity)
                    ? Math.max(0.25, Math.min(1.0, entity)) : 0.5;
            this.maxEntityRenderDistance = clamp(entityRenderDistance, 16, 256);
            this.enableEntityOcclusionCulling = enableEntityOcclusionCulling;
            this.maxOcclusionChecksPerTick = clamp(maxOcclusionChecksPerTick, 0, 512);
            this.adaptiveRenderDistance = adaptiveRenderDistance;
            this.minRenderDistance = clamp(minRenderDistance, 2, 16);
            this.targetFps = clamp(targetFps, 20, 240);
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
                properties.setProperty("enabled", "true");
                properties.setProperty("logPerformanceStats", "true");
                properties.setProperty("maxRenderDistance", "6");
                properties.setProperty("maxSimulationDistance", "4");
                properties.setProperty("maxEntityDistance", "0.5");
                properties.setProperty("maxEntityRenderDistance", "64");
                properties.setProperty("enableEntityOcclusionCulling", "false");
                properties.setProperty("maxOcclusionChecksPerTick", "32");
                properties.setProperty("adaptiveRenderDistance", "false");
                properties.setProperty("minRenderDistance", "4");
                properties.setProperty("targetFps", "45");
                try {
                    Files.createDirectories(path.getParent());
                    try (Writer writer = Files.newBufferedWriter(path)) {
                        properties.store(writer, "Yaroxoptimized 2.0 client settings");
                    }
                } catch (IOException exception) {
                    LOGGER.warn("Could not create config file; using safe defaults.", exception);
                }
            }

            return new PerformanceConfig(
                    Boolean.parseBoolean(properties.getProperty("enabled", "true").trim()),
                    Boolean.parseBoolean(properties.getProperty("logPerformanceStats", "true").trim()),
                    parseInt(properties, "maxRenderDistance", 6),
                    parseInt(properties, "maxSimulationDistance", 4),
                    parseDouble(properties, "maxEntityDistance", 0.5),
                    parseInt(properties, "maxEntityRenderDistance", 64),
                    Boolean.parseBoolean(properties.getProperty("enableEntityOcclusionCulling", "false").trim()),
                    parseInt(properties, "maxOcclusionChecksPerTick", 32),
                    Boolean.parseBoolean(properties.getProperty("adaptiveRenderDistance", "false").trim()),
                    parseInt(properties, "minRenderDistance", 4),
                    parseInt(properties, "targetFps", 45)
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
