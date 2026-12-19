package com.yarox.optimized;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initial entry point for Yaroxoptimized.
 * This starter release does not yet implement FPS-boosting features.
 */
public final class Yaroxoptimized implements ClientModInitializer {
    public static final String MOD_ID = "yaroxoptimized";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Yaroxoptimized 1.0.0 initialized for Minecraft 26.3.");
    }
}
