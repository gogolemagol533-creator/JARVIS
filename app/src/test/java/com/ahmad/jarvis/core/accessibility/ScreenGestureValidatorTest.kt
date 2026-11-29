package com.ahmad.jarvis.core.accessibility

import org.junit.Assert.*
import org.junit.Test

class ScreenGestureValidatorTest {
    @Test fun acceptsPointsInsideDisplayAndRejectsEdgesOutside() {
        assertTrue(ScreenGestureValidator.isPointInside(0f, 0f, 1080, 2400))
        assertTrue(ScreenGestureValidator.isPointInside(1079.99f, 2399.99f, 1080, 2400))
        assertFalse(ScreenGestureValidator.isPointInside(1080f, 500f, 1080, 2400))
        assertFalse(ScreenGestureValidator.isPointInside(-0.1f, 500f, 1080, 2400))
    }

    @Test fun rejectsNonFiniteAndInvalidDisplaySizes() {
        assertFalse(ScreenGestureValidator.isPointInside(Float.NaN, 10f, 100, 100))
        assertFalse(ScreenGestureValidator.isPointInside(Float.POSITIVE_INFINITY, 10f, 100, 100))
        assertFalse(ScreenGestureValidator.isPointInside(10f, 10f, 0, 100))
    }

    @Test fun swipeRequiresBothEndpointsInsideDisplay() {
        assertTrue(ScreenGestureValidator.isSwipeInside(10f, 10f, 90f, 90f, 100, 100))
        assertFalse(ScreenGestureValidator.isSwipeInside(10f, 10f, 100f, 90f, 100, 100))
        assertFalse(ScreenGestureValidator.isSwipeInside(-1f, 10f, 90f, 90f, 100, 100))
    }

    @Test fun gestureDurationIsBounded() {
        assertEquals(100L, ScreenGestureValidator.safeDuration(-10))
        assertEquals(400L, ScreenGestureValidator.safeDuration(400))
        assertEquals(1500L, ScreenGestureValidator.safeDuration(9000))
    }
}
