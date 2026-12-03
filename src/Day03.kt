import kotlin.math.min

fun main() {
    val input = readInput("day03")
    var axisAlignedSquares = 0
    var totalSquares = 0
    val maxX = input[0].lastIndex
    val maxY = input.lastIndex
    for (y in input.indices) {
        for (x in input[y].indices) {
            if (input[y][x] != '#') continue
            val maxDy = min(maxY - y, x)
            for (dy in 0..maxDy) {
                val maxDx = min(maxX - x, maxY - y - dy)
                for (dx in 1..maxDx) {
                    if (input[y + dy][x + dx] != '#') continue
                    // Rotate (dx, dy) to (-dy, dx) to locate the other two corners.
                    if (input[y + dx][x - dy] != '#') continue
                    if (input[y + dy + dx][x + dx - dy] != '#') continue
                    if (dy == 0) axisAlignedSquares++
                    totalSquares++
                }
            }
        }
    }

    println(axisAlignedSquares)
    println(totalSquares)
}
