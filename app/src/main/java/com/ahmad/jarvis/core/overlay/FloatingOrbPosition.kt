package com.ahmad.jarvis.core.overlay

/** Pure geometry for floating-orb placement; offsets are WindowManager gravity offsets. */
object FloatingOrbPosition {
    fun clampX(x: Int, screenWidth: Int, orbWidth: Int): Int =
        x.coerceIn(0, (screenWidth - orbWidth).coerceAtLeast(0))

    fun clampY(y: Int, screenHeight: Int, orbHeight: Int): Int =
        y.coerceIn(0, (screenHeight - orbHeight).coerceAtLeast(0))

    fun nearestEdgeX(currentX: Int, screenWidth: Int, orbWidth: Int): Int {
        val maxX = (screenWidth - orbWidth).coerceAtLeast(0)
        return if (currentX + orbWidth / 2 < screenWidth / 2) 0 else maxX
    }
}
