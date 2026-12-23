package com.flipfocus.app.sensor

import kotlin.math.sqrt

class FaceDownClassifier(
    private val alpha: Float = 0.25f,
    private val enterThreshold: Float = -0.80f,
    private val exitThreshold: Float = -0.55f
) {
    private var gx = 0f
    private var gy = 0f
    private var gz = 0f
    private var initialized = false

    var isFaceDown: Boolean = false
        private set

    fun reset() {
        initialized = false
        isFaceDown = false
    }

    fun update(x: Float, y: Float, z: Float): Boolean {
        if (!initialized) {
            gx = x
            gy = y
            gz = z
            initialized = true
        } else {
            gx += alpha * (x - gx)
            gy += alpha * (y - gy)
            gz += alpha * (z - gz)
        }
        val norm = sqrt(gx * gx + gy * gy + gz * gz)
        if (norm < 1f) return isFaceDown

        val zRatio = gz / norm
        isFaceDown = if (isFaceDown) zRatio < exitThreshold else zRatio < enterThreshold
        return isFaceDown
    }
}