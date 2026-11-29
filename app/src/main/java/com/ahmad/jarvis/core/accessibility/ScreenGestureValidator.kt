package com.ahmad.jarvis.core.accessibility

/** Validates accessibility gesture coordinates against the active display bounds. */
object ScreenGestureValidator {
    fun isPointInside(x: Float, y: Float, width: Int, height: Int): Boolean =
        x.isFinite() && y.isFinite() && width > 0 && height > 0 &&
            x >= 0f && y >= 0f && x < width.toFloat() && y < height.toFloat()

    fun isSwipeInside(
        x1: Float, y1: Float, x2: Float, y2: Float, width: Int, height: Int
    ): Boolean = isPointInside(x1, y1, width, height) &&
        isPointInside(x2, y2, width, height)

    fun safeDuration(durationMillis: Long): Long = durationMillis.coerceIn(100L, 1500L)
}
