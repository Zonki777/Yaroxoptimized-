package com.yarox.optimized;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdaptiveRenderDistanceControllerTest {
    @Test
    void lowersDistanceByOneBelowLowThreshold() {
        assertEquals(5, AdaptiveRenderDistanceController.nextDistance(6, 36, 45, 4, 8));
    }

    @Test
    void raisesDistanceByOneAboveHighThreshold() {
        assertEquals(7, AdaptiveRenderDistanceController.nextDistance(6, 58, 45, 4, 8));
    }

    @Test
    void keepsDistanceInsideHysteresisBand() {
        assertEquals(6, AdaptiveRenderDistanceController.nextDistance(6, 45, 45, 4, 8));
        assertEquals(6, AdaptiveRenderDistanceController.nextDistance(6, 37, 45, 4, 8));
        assertEquals(6, AdaptiveRenderDistanceController.nextDistance(6, 57, 45, 4, 8));
    }

    @Test
    void neverMovesBelowConfiguredMinimum() {
        assertEquals(4, AdaptiveRenderDistanceController.nextDistance(4, 10, 45, 4, 8));
    }

    @Test
    void neverMovesAboveProfileMaximum() {
        assertEquals(8, AdaptiveRenderDistanceController.nextDistance(8, 200, 45, 4, 8));
    }

    @Test
    void clampsCurrentDistanceIntoValidBounds() {
        assertEquals(4, AdaptiveRenderDistanceController.nextDistance(1, 45, 45, 4, 8));
        assertEquals(8, AdaptiveRenderDistanceController.nextDistance(40, 45, 45, 4, 8));
    }

    @Test
    void configuredMinimumAboveMaximumCannotInvertBounds() {
        assertEquals(6, AdaptiveRenderDistanceController.nextDistance(5, 45, 45, 12, 6));
    }

    @Test
    void ignoresUnavailableFpsSample() {
        assertEquals(6, AdaptiveRenderDistanceController.nextDistance(6, 0, 45, 4, 8));
    }
}
