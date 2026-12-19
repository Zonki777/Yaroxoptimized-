package com.yarox.optimized;

/**
 * Pure adaptive-distance decision logic, separated from Minecraft APIs so
 * boundary behavior can be unit-tested without launching the game.
 */
public final class AdaptiveRenderDistanceController {
    private AdaptiveRenderDistanceController() {
    }

    public static int nextDistance(int current, int fps, int targetFps,
                                   int configuredMinimum, int profileMaximum) {
        int maximum = Math.max(2, Math.min(32, profileMaximum));
        int minimum = Math.max(2, Math.min(maximum, configuredMinimum));
        int boundedCurrent = Math.max(minimum, Math.min(maximum, current));

        if (fps <= 0) {
            return boundedCurrent;
        }
        if (fps < targetFps - 8 && boundedCurrent > minimum) {
            return boundedCurrent - 1;
        }
        if (fps > targetFps + 12 && boundedCurrent < maximum) {
            return boundedCurrent + 1;
        }
        return boundedCurrent;
    }
}
