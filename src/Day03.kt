import kotlin.math.min

fun main() {
    fun Array<BooleanArray>.countSquares(): Int {
        var squares = 0
        for (y in indices) {
            for (x in this[y].indices) {
                if (!this[y][x]) continue
                val maxSize = min(this[y].lastIndex - x, lastIndex - y)
                for (size in 1..maxSize) {
                    if (!this[y][x + size]) continue
                    if (!this[y + size][x]) continue
                    if (!this[y + size][x + size]) continue
                    squares++
                }
            }
        }
        return squares
    }
    fun Array<BooleanArray>.countSquaresWithRotations(): Int {
        var squares = 0
        val maxX = this[0].lastIndex
        val maxY = lastIndex
        for (y in indices) {
            for (x in this[y].indices) {
                if (!this[y][x]) continue
                val maxDy = min(maxY - y, x)
                for (dy in 0..maxDy) {
                    val maxDx = min(maxX - x, maxY - y - dy)
                    for (dx in 1..maxDx) {
                        if (!this[y + dy][x + dx]) continue
                        if (!this[y + dx][x - dy]) continue
                        if (!this[y + dy + dx][x + dx - dy]) continue
                        squares++
                    }
                }
            }
        }
        return squares
    }
    val input = readInput("day03")
    val map = Array(input.size) { y -> BooleanArray(input[y].length) { x -> input[y][x] == '#' } }
    println(map.countSquares())
    println(map.countSquaresWithRotations())
}
