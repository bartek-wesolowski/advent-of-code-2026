import kotlin.math.sqrt

private const val TARGET_NODE = 2026

private data class Coordinates(val x: Int, val y: Int) {
    operator fun plus(other: Coordinates) = Coordinates(x + other.x, y + other.y)
    operator fun minus(other: Coordinates) = Coordinates(x - other.x, y - other.y)

    fun transform(swapAxes: Boolean, signX: Int, signY: Int) = if (swapAxes) {
        Coordinates(signX * y, signY * x)
    } else {
        Coordinates(signX * x, signY * y)
    }
}

fun main() {
    val graph = createGraph(readInput("day06"))
    val gridSize = sqrt(graph.size.toDouble()).toInt()
    val row = IntArray(gridSize)
    val positions = IntArray(TARGET_NODE + 1) { -1 }
    val corner = graph.entries.first { it.value.size == 2 }.key
    row[0] = corner
    positions[corner] = 0

    for (x in 1 until gridSize) {
        val node = graph.getValue(row[x - 1])
            .first { positions[it] == -1 && graph.getValue(it).size < 4 }
        row[x] = node
        positions[node] = x
    }

    val middle = gridSize / 2
    for (y in 1 until gridSize) {
        for (x in row.indices) {
            // The cell below is the only unplaced neighbor of the cell above.
            val node = graph.getValue(row[x]).first { positions[it] == -1 }
            row[x] = node
            positions[node] = y * gridSize + x
        }
        if (y == middle) println(row[middle])
    }

    fun coordinates(node: Int): Coordinates {
        val position = positions[node]
        return Coordinates(position % gridSize, position / gridSize)
    }

    val origin = coordinates(1)
    val expectedOrigin = Coordinates(47, 30)
    val secondOffset = coordinates(2) - origin
    val thirdOffset = coordinates(3) - origin
    val targetOffset = coordinates(TARGET_NODE) - origin
    val expectedSecondOffset = Coordinates(29, 59) - expectedOrigin
    val expectedThirdOffset = Coordinates(56, 35) - expectedOrigin

    for (swapAxes in listOf(false, true)) {
        for (signX in -1..1 step 2) {
            for (signY in -1..1 step 2) {
                if (
                    secondOffset.transform(swapAxes, signX, signY) == expectedSecondOffset &&
                    thirdOffset.transform(swapAxes, signX, signY) == expectedThirdOffset
                ) {
                    val target = expectedOrigin + targetOffset.transform(swapAxes, signX, signY)
                    println("${target.x},${target.y}")
                    return
                }
            }
        }
    }
}

private fun createGraph(input: List<String>): Map<Int, List<Int>> {
    val graph = mutableMapOf<Int, MutableList<Int>>()
    for (line in input) {
        val separator = line.indexOf('-')
        val node = Integer.parseInt(line, 0, separator, 10)
        val neighbors = graph.getOrPut(node) { ArrayList(4) }
        var start = separator + 1
        while (true) {
            val comma = line.indexOf(',', start)
            val end = if (comma == -1) line.length else comma
            val neighbor = Integer.parseInt(line, start, end, 10)
            neighbors.add(neighbor)
            graph.getOrPut(neighbor) { ArrayList(4) }.add(node)
            if (comma == -1) break
            start = comma + 1
        }
    }
    return graph
}
