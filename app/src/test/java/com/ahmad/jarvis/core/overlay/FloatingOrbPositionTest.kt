package com.ahmad.jarvis.core.overlay

import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingOrbPositionTest {
    @Test fun clampsOffsetToScreenEdges() {
        assertEquals(0, FloatingOrbPosition.clampX(-40, 1080, 60))
        assertEquals(1020, FloatingOrbPosition.clampX(2000, 1080, 60))
        assertEquals(0, FloatingOrbPosition.clampY(-1, 2400, 60))
        assertEquals(2340, FloatingOrbPosition.clampY(5000, 2400, 60))
    }

    @Test fun smallScreenDoesNotProduceNegativeOffsets() {
        assertEquals(0, FloatingOrbPosition.clampX(30, 40, 60))
        assertEquals(0, FloatingOrbPosition.clampY(30, 40, 60))
    }

    @Test fun choosesNearestHorizontalEdge() {
        assertEquals(0, FloatingOrbPosition.nearestEdgeX(100, 1080, 60))
        assertEquals(1020, FloatingOrbPosition.nearestEdgeX(900, 1080, 60))
    }
}
