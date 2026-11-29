package org.polyfrost.redaction.client.features

import kotlin.math.exp

class FrameEase {
    private var lastFrameNs = System.nanoTime()

    fun tick(): Float {
        val now = System.nanoTime()
        val seconds = (now - lastFrameNs) / 1e9f
        lastFrameNs = now
        return seconds
    }

    fun factor(speed: Float): Float = factor(tick(), speed)

    companion object {
        fun factor(seconds: Float, speed: Float): Float = 1f - exp(-seconds * speed)
    }
}
