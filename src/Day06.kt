import kotlin.math.sqrt

private data class Coordinates(val x: Int, val y: Int)

fun main() {
    val graph = createGraph(readInput("day06"))
    val gridSize = sqrt(graph.size.toDouble()).toInt()
    val grid = Array(gridSize) { IntArray(gridSize) { 0 } }
    grid[0][0] = graph.filter { (_, neighbors) -> neighbors.size == 2 }.map { (node, _) -> node }.first()
    val nodeCoordinates = Array(2027) { Coordinates(0, 0) }
    val placed = BooleanArray(2027) { false }
    placed[grid[0][0]] = true
    for (x in 1..grid.lastIndex) {
        grid[x][0] = graph.getValue(grid[x - 1][0])
            .first { !placed[it] && graph.getValue(it).size < 4 }
        val value = grid[x][0]
        placed[value] = true
        nodeCoordinates[value] = Coordinates(x, 0)
    }
    for (y in 1..grid.lastIndex) {
        for (x in grid.indices) {
            val top = grid[x][y - 1]
            val options = graph.getValue(top).toMutableSet()
            options.removeIf { placed[it] }
            val value = options.single()
            grid[x][y] = value
            placed[value] = true
            nodeCoordinates[value] = Coordinates(x, y)
        }
    }
    println(grid[gridSize / 2][gridSize / 2])
    val constraints = listOf(
        1 to Coordinates(47, 30),
        2 to Coordinates(29, 59),
        3 to Coordinates(56, 35),
    )
    for (swapped in setOf(true, false)) {
        for (signX in setOf(-1, 1)) {
            for (signY in setOf(-1, 1)) {
                val (anchor, expected) = constraints.first()
                val actual = nodeCoordinates[anchor]
                val dx = expected.x - signX * (if (swapped) actual.y else actual.x)
                val dy = expected.y - signY * (if (swapped) actual.x else actual.y)
                if (
                    constraints.all { constraint ->
                        val actualCoordinate = nodeCoordinates[constraint.first]
                        val x = signX * (if (swapped) actualCoordinate.y else actualCoordinate.x) + dx
                        val y = signY * (if (swapped) actualCoordinate.x else actualCoordinate.y) + dy
                        constraint.second.x == x && constraint.second.y == y
                    }
                ) {
                    val coordinate2026 = nodeCoordinates[2026]
                    val x2026 = signX * (if (swapped) coordinate2026.y else coordinate2026.x) + dx
                    val y2026 = signY * (if (swapped) coordinate2026.x else coordinate2026.y) + dy
                    println("$x2026,$y2026")
                }
            }
        }
    }
}

private fun createGraph(input: List<String>): Map<Int, List<Int>> = buildMap<Int, MutableList<Int>> {
    for (line in input) {
        val i = line.substring(0, line.indexOf('-')).toInt()
        for (j in line.substring(line.indexOf('-') + 1).split(',').map { it.toInt() }) {
            if (i !in this) {
                put(i, mutableListOf(j))
            } else {
                getValue(i).add(j)
            }
            if (j !in this) {
                put(j, mutableListOf(i))
            } else {
                getValue(j).add(i)
            }
        }
    }
}