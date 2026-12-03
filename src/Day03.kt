import kotlin.math.min

fun main() {
    fun List<String>.countSquares(): Pair<Int, Int> {
        var axisAlignedSquares = 0
        var totalSquares = 0
        val maxX = this[0].lastIndex
        val maxY = lastIndex
        for (y in indices) {
            for (x in this[y].indices) {
                if (this[y][x] != '#') continue
                val maxDy = min(maxY - y, x)
                for (dy in 0..maxDy) {
                    val maxDx = min(maxX - x, maxY - y - dy)
                    for (dx in 1..maxDx) {
                        if (this[y + dy][x + dx] != '#') continue
                        // Rotate (dx, dy) to (-dy, dx) to locate the other two corners.
                        if (this[y + dx][x - dy] != '#') continue
                        if (this[y + dy + dx][x + dx - dy] != '#') continue
                        if (dy == 0) axisAlignedSquares++
                        totalSquares++
                    }
                }
            }
        }
        return axisAlignedSquares to totalSquares
    }

    val (axisAlignedSquares, totalSquares) = readInput("day03").countSquares()
    println(axisAlignedSquares)
    println(totalSquares)
}
