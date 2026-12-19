package org.polyfrost.redaction.client.features.particles

class ParticleGrid(
    val width: Int,
    val height: Int,
    val cellSize: Int,
    val margin: Int,
) {
    @PublishedApi internal val columns = ((width + margin * 2) / cellSize).coerceAtLeast(1)

    @PublishedApi internal val rows = ((height + margin * 2) / cellSize).coerceAtLeast(1)

    @PublishedApi internal val cellStart = IntArray(rows * columns + 1)

    @PublishedApi internal var order = IntArray(0)
    private val fillAt = IntArray(rows * columns)

    fun rebuild(particles: List<Particle>) {
        if (order.size < particles.size) order = IntArray(particles.size)
        cellStart.fill(0)
        for (particle in particles) cellStart[cellOf(particle.x, particle.y) + 1]++
        for (cell in 1 until cellStart.size) cellStart[cell] += cellStart[cell - 1]
        cellStart.copyInto(fillAt, endIndex = fillAt.size)
        for ((i, particle) in particles.withIndex()) order[fillAt[cellOf(particle.x, particle.y)]++] = i
    }

    inline fun forEachNear(x: Float, y: Float, action: (index: Int) -> Unit) {
        val cellX = column(x)
        val cellY = row(y)
        for (gy in (cellY - 1).coerceAtLeast(0)..(cellY + 1).coerceAtMost(rows - 1)) {
            for (gx in (cellX - 1).coerceAtLeast(0)..(cellX + 1).coerceAtMost(columns - 1)) {
                val cell = gy * columns + gx
                for (k in cellStart[cell] until cellStart[cell + 1]) action(order[k])
            }
        }
    }

    @PublishedApi internal fun column(x: Float) = ((x + margin) / cellSize).toInt().coerceIn(0, columns - 1)

    @PublishedApi internal fun row(y: Float) = ((y + margin) / cellSize).toInt().coerceIn(0, rows - 1)
    private fun cellOf(x: Float, y: Float) = row(y) * columns + column(x)
}
