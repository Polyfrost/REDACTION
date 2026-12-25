package org.polyfrost.redaction.client.features.particles

//? if >=1.21.8 {
import org.joml.Matrix3x2fc
//?} else if >1.8.9
//import com.mojang.blaze3d.vertex.PoseStack

//? if >1.8.9 {
import com.mojang.blaze3d.vertex.VertexConsumer
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.vertex.BufferBuilder
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
*///?}
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.redaction.client.RedactionConfig
import org.polyfrost.redaction.client.RedactionConfig.LINES_ALL
import org.polyfrost.redaction.client.RedactionConfig.LINES_TO_CURSOR
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

object ParticleRenderer {
    private const val TWO_PI = PI * 2.0
    private const val SEGMENTS = 8
    private const val MAX_LINES = 20_000
    private const val CURSOR_EDGE_FADE = 1f / 3f
    private const val STEP = TWO_PI.toFloat() / SEGMENTS
    private val CIRCLE_X = FloatArray(SEGMENTS + 1) { sin(it * STEP) }
    private val CIRCLE_Y = FloatArray(SEGMENTS + 1) { cos(it * STEP) }

    private var grid: ParticleGrid? = null

    private var lineCorners = FloatArray(0)
    private var lineColors = IntArray(0)
    private var lineCount = 0

    fun findLines(particles: List<Particle>, mouseX: Float, mouseY: Float, width: Int, height: Int, margin: Float) {
        lineCount = 0
        val mode = RedactionConfig.lineMode
        val mouseRange = RedactionConfig.mouseRange
        val lineColor = RedactionConfig.lineColor.argb
        val flakeColors = RedactionConfig.lineFlakeColors

        if (mode == LINES_TO_CURSOR) {
            for (particle in particles) {
                if (!particle.isNear(mouseX, mouseY, mouseRange)) continue
                addLine(particle.x, particle.y, mouseX, mouseY, mouseRange, if (flakeColors) particle.color else lineColor, lineColor)
            }
            return
        }

        val distance = RedactionConfig.lineDistance
        val cellSize = ceil(distance).toInt().coerceAtLeast(1)
        val gridMargin = ceil(margin).toInt()
        val grid = grid?.takeIf { it.width == width && it.height == height && it.cellSize == cellSize && it.margin == gridMargin }
            ?: ParticleGrid(width, height, cellSize, gridMargin).also { grid = it }
        grid.rebuild(particles)

        val all = mode == LINES_ALL
        val screenWidth = width.toFloat()
        val screenHeight = height.toFloat()
        val padding = RedactionConfig.lineWidth / 2f

        for ((i, particle) in particles.withIndex()) {
            if (lineCount >= MAX_LINES) break
            if (all) {
                if (particle.isOffscreen(screenWidth, screenHeight, distance + padding)) continue
            } else if (!particle.isNear(mouseX, mouseY, mouseRange)) continue

            grid.forEachNear(particle.x, particle.y) { j ->
                if (j == i) return@forEachNear
                val other = particles[j]
                if (j < i && (all || other.isNear(mouseX, mouseY, mouseRange))) return@forEachNear
                if (!other.isNear(particle.x, particle.y, distance)) return@forEachNear
                if (all && !lineMayBeVisible(particle, other, screenWidth, screenHeight, padding)) return@forEachNear
                val color0 = if (flakeColors) particle.color else lineColor
                val color1 = if (flakeColors) other.color else lineColor
                val strength = if (all) 1f else max(
                    cursorStrength(particle, mouseX, mouseY, mouseRange),
                    cursorStrength(other, mouseX, mouseY, mouseRange)
                )
                addLine(particle.x, particle.y, other.x, other.y, distance, color0, color1, strength)
            }
        }
    }

    internal fun lineMayBeVisible(first: Particle, second: Particle, width: Float, height: Float, padding: Float): Boolean =
        !(
            (first.x < -padding && second.x < -padding) ||
                (first.x > width + padding && second.x > width + padding) ||
                (first.y < -padding && second.y < -padding) ||
                (first.y > height + padding && second.y > height + padding)
            )

    private fun cursorStrength(particle: Particle, mouseX: Float, mouseY: Float, mouseRange: Float): Float {
        val depth = 1f - Particle.distance(particle.x - mouseX, particle.y - mouseY) / mouseRange
        return (depth / CURSOR_EDGE_FADE).coerceIn(0f, 1f)
    }

    private fun addLine(
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        limit: Float,
        color0: Int,
        color1: Int,
        strength: Float = 1f
    ) {
        val dx = x1 - x0
        val dy = y1 - y0
        val length = sqrt(dx * dx + dy * dy)
        if (length <= 0f) return
        val reach = (Particle.distance(dx, dy) / limit).coerceIn(0f, 1f)
        val halfWidth = RedactionConfig.lineWidth / 2f * ParticleManager.appearScale *
            if (RedactionConfig.lineWidthByDistance) (1f - reach) * strength else 1f
        val offsetX = dy / length * halfWidth
        val offsetY = -dx / length * halfWidth

        val at = lineCount * 8
        if (at == lineCorners.size) {
            lineCorners = lineCorners.copyOf(max(at * 2, 2048))
            lineColors = lineColors.copyOf(lineCorners.size / 4)
        }
        lineCorners[at] = x0 + offsetX
        lineCorners[at + 1] = y0 + offsetY
        lineCorners[at + 2] = x1 + offsetX
        lineCorners[at + 3] = y1 + offsetY
        lineCorners[at + 4] = x1 - offsetX
        lineCorners[at + 5] = y1 - offsetY
        lineCorners[at + 6] = x0 - offsetX
        lineCorners[at + 7] = y0 - offsetY
        lineColors[lineCount * 2] = faded(color0, reach, strength)
        lineColors[lineCount * 2 + 1] = faded(color1, reach, strength)
        lineCount++
    }

    private fun faded(color: Int, reach: Float, strength: Float): Int {
        val alpha = (if (RedactionConfig.lineFade) 1f - reach else 1f) * strength * ParticleManager.appearAlpha
        return Particle.applyAlpha(color, alpha)
    }

    private fun flakeColor(particle: Particle): Int = Particle.applyAlpha(particle.color, ParticleManager.appearAlpha)

    //? if >1.8.9 {
    fun drawParticles(
        vertexConsumer: VertexConsumer,
        //? if >=1.21.8 {
        pose: Matrix3x2fc,
        //?} else
        //pose: PoseStack,
        particles: Collection<Particle>
    ) {
        val width = mc.window.guiScaledWidth.toFloat()
        val height = mc.window.guiScaledHeight.toFloat()
        for (particle in particles) {
            val cx = particle.x
            val cy = particle.y
            val size = particle.size * ParticleManager.appearScale
            if (particle.isOffscreen(width, height, size)) continue
            val color = flakeColor(particle)
            for (s in 0 until SEGMENTS) {
                vertexConsumer
                    .addVertex(pose, cx, cy).setColor(color)
                    .addVertex(pose, cx + CIRCLE_X[s] * size, cy + CIRCLE_Y[s] * size).setColor(color)
                    .addVertex(pose, cx + CIRCLE_X[s + 1] * size, cy + CIRCLE_Y[s + 1] * size).setColor(color)
            }
        }
    }

    fun drawLines(
        vertexConsumer: VertexConsumer,
        //? if >=1.21.8 {
        pose: Matrix3x2fc,
        //?} else
        //pose: PoseStack,
    ) {
        for (line in 0 until lineCount) {
            val at = line * 8
            val start = lineColors[line * 2]
            val end = lineColors[line * 2 + 1]
            vertexConsumer
                .addVertex(pose, lineCorners[at], lineCorners[at + 1]).setColor(start)
                .addVertex(pose, lineCorners[at + 2], lineCorners[at + 3]).setColor(end)
                .addVertex(pose, lineCorners[at + 4], lineCorners[at + 5]).setColor(end)
                .addVertex(pose, lineCorners[at + 6], lineCorners[at + 7]).setColor(start)
        }
    }

    private fun VertexConsumer.addVertex(
        //? if >=1.21.8 {
        pose: Matrix3x2fc,
        //?} else
        //pose: PoseStack,
        x: Float,
        y: Float
    ): VertexConsumer {
        //? if >=1.21.8 {
        return this.addVertexWith2DPose(
            pose,
            x,
            y,
        )
        //?} else
        //return this.addVertex(pose.last(), x, y, 0f)
    }
    //?}

    //? if =1.8.9 {
    /*fun drawParticles(particles: Collection<Particle>) {
        GlStateManager.enableBlend()
        GlStateManager.disableTexture()
        GlStateManager.disableAlphaTest()
        GlStateManager.blendFuncSeparate(770, 771, 1, 771)

        val tess = Tesselator.getInstance()
        val buf = tess.buffer

        buf.begin(4, DefaultVertexFormat.POSITION_COLOR)
        val width = mc.window.guiScaledWidth.toFloat()
        val height = mc.window.guiScaledHeight.toFloat()
        for (particle in particles) {
            val cx = particle.x
            val cy = particle.y
            val size = particle.size * ParticleManager.appearScale
            if (particle.isOffscreen(width, height, size)) continue
            val color = flakeColor(particle)
            for (s in 0 until SEGMENTS) {
                buf.vertex(cx.toDouble(), cy.toDouble(), 0.0).argb(color).nextVertex()
                buf.vertex((cx + CIRCLE_X[s] * size).toDouble(), (cy + CIRCLE_Y[s] * size).toDouble(), 0.0).argb(color).nextVertex()
                buf.vertex((cx + CIRCLE_X[s + 1] * size).toDouble(), (cy + CIRCLE_Y[s + 1] * size).toDouble(), 0.0).argb(color).nextVertex()
            }
        }
        tess.end()

        GlStateManager.enableTexture()
        GlStateManager.enableAlphaTest()
        GlStateManager.disableBlend()
        GlStateManager.color4f(1f, 1f, 1f, 1f)
    }

    fun drawLines() {
        if (lineCount == 0) return

        GlStateManager.enableBlend()
        GlStateManager.disableTexture()
        GlStateManager.disableAlphaTest()
        GlStateManager.disableCull()
        GlStateManager.blendFuncSeparate(770, 771, 1, 771)
        GlStateManager.shadeModel(7425)

        val tess = Tesselator.getInstance()
        val buf = tess.buffer

        buf.begin(7, DefaultVertexFormat.POSITION_COLOR)
        for (line in 0 until lineCount) {
            val at = line * 8
            val start = lineColors[line * 2]
            val end = lineColors[line * 2 + 1]
            buf.vertex(lineCorners[at].toDouble(), lineCorners[at + 1].toDouble(), 0.0).argb(start).nextVertex()
            buf.vertex(lineCorners[at + 2].toDouble(), lineCorners[at + 3].toDouble(), 0.0).argb(end).nextVertex()
            buf.vertex(lineCorners[at + 4].toDouble(), lineCorners[at + 5].toDouble(), 0.0).argb(end).nextVertex()
            buf.vertex(lineCorners[at + 6].toDouble(), lineCorners[at + 7].toDouble(), 0.0).argb(start).nextVertex()
        }
        tess.end()

        GlStateManager.shadeModel(7424)
        GlStateManager.enableTexture()
        GlStateManager.enableAlphaTest()
        GlStateManager.enableCull()
        GlStateManager.disableBlend()
        GlStateManager.color4f(1f, 1f, 1f, 1f)
    }

    internal fun BufferBuilder.argb(color: Int): BufferBuilder = color(
        (color shr 16 and 0xFF) / 255f,
        (color shr 8 and 0xFF) / 255f,
        (color and 0xFF) / 255f,
        (color ushr 24) / 255f
    )
    *///?}
}
