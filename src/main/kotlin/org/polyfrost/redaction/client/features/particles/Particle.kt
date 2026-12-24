package org.polyfrost.redaction.client.features.particles

import org.polyfrost.redaction.client.RedactionConfig
import org.polyfrost.redaction.client.RedactionConfig.SHAPE_SQUARE
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

class Particle(
    initialX: Float,
    initialY: Float
) {
    companion object {
        const val MAX_SIZE = 1.6f
        private const val PUSH_DRAG = 0.92f

        fun lerpArgb(a: Int, b: Int, t: Float): Int {
            var out = 0
            for (shift in 0..24 step 8) {
                val ca = (a ushr shift) and 0xFF
                val cb = (b ushr shift) and 0xFF
                out = out or ((ca + (cb - ca) * t).roundToInt() shl shift)
            }
            return out
        }

        fun applyAlpha(argb: Int, alphaMultiplier: Float): Int {
            if (alphaMultiplier >= 1f) return argb
            val a = ((argb ushr 24) * alphaMultiplier).toInt()
            return (argb and 0x00FFFFFF) or (a shl 24)
        }

        fun distance(dx: Float, dy: Float): Float =
            if (RedactionConfig.rangeShape == SHAPE_SQUARE) max(abs(dx), abs(dy)) else sqrt(dx * dx + dy * dy)
    }

    private val colorPosition = Random.nextFloat()

    var color = 0
        private set

    var baseX = initialX
        private set
    var baseY = initialY
        private set

    var x: Float = initialX
        private set
    var y: Float = initialY
        private set

    private val ySpeed = Random.nextFloat() * 0.5f
    private val xSpeed = Random.nextFloat() * 0.5f

    private var pushX = 0f
    private var pushY = 0f

    private val sizeRoll = Random.nextFloat()

    val size: Float get() = MAX_SIZE * (1f - RedactionConfig.snowSizeVariation * sizeRoll)

    val depth: Float get() = size / MAX_SIZE

    fun move(frames: Float, margin: Float, width: Float, height: Float) {
        baseX += (xSpeed * RedactionConfig.snowSpeed + pushX) * frames
        baseY += (ySpeed * RedactionConfig.snowSpeed + RedactionConfig.snowGravity + pushY) * frames

        val drag = PUSH_DRAG.pow(frames)
        pushX *= drag
        pushY *= drag

        val spanX = width + margin * 2
        val spanY = height + margin * 2
        if (baseX > width + margin) baseX -= spanX else if (baseX < -margin) baseX += spanX
        if (baseY > height + margin) baseY -= spanY else if (baseY < -margin) baseY += spanY
    }

    fun push(x: Float, y: Float) {
        pushX += x
        pushY += y
    }

    fun place(offsetX: Float, offsetY: Float) {
        x = baseX + offsetX
        y = baseY + offsetY

        val snow = RedactionConfig.snowColor
        color = if (snow.gradientEnabled) lerpArgb(snow.argb, snow.gradientArgb, colorPosition) else snow.argb
    }

    fun isNear(otherX: Float, otherY: Float, range: Float): Boolean = distance(x - otherX, y - otherY) < range

    fun isOffscreen(width: Float, height: Float, beyond: Float = 0f): Boolean =
        x < -beyond || y < -beyond || x > width + beyond || y > height + beyond
}
