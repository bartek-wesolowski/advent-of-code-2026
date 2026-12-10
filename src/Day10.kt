import java.util.PriorityQueue

private data class Day10Coordinates(val x: Int, val y: Int)

private val robotDirections = listOf(Day10Coordinates(0, -1), Day10Coordinates(0, 1), Day10Coordinates(-1, 0), Day10Coordinates(1, 0))

fun main() {
    var part1 = 1L
    var part2 = 1L
    for (region in 1..5) {
        val map = readInput("day10_region$region")
        val robots = mutableListOf<Day10Coordinates>()
        val shelters = mutableListOf<Day10Coordinates>()
        for (y in map.indices) {
            for (x in map[y].indices) {
                when (map[y][x]) {
                    '@' -> robots.add(Day10Coordinates(x, y))
                    'S' -> shelters.add(Day10Coordinates(x, y))
                }
            }
        }

        val distances = distancesToShelters(map, shelters)
        // Each region's connected components have one robot and one shelter apiece.
        part1 *= robots.sumOf { (x, y) ->
            val distance = distances[y][x]
            check(distance >= 0) { "Robot at ($x, $y) cannot reach a shelter" }
            distance
        }
        part2 *= countInstructionsInBroadcastMode(map, robots, distances)
    }
    println(part1)
    println(part2)
}

private fun List<String>.isOpen(x: Int, y: Int): Boolean =
    y in indices && x in this[y].indices && this[y][x] != '#'

private fun distancesToShelters(map: List<String>, shelters: List<Day10Coordinates>): Array<IntArray> {
    val distances = Array(map.size) { y -> IntArray(map[y].length) { -1 } }
    val toCheck = ArrayDeque(shelters)
    for ((x, y) in shelters) {
        distances[y][x] = 0
    }
    while (toCheck.isNotEmpty()) {
        val (x, y) = toCheck.removeFirst()
        val nextDistance = distances[y][x] + 1
        for ((dx, dy) in robotDirections) {
            val nextX = x + dx
            val nextY = y + dy
            if (!map.isOpen(nextX, nextY) || distances[nextY][nextX] >= 0) continue
            distances[nextY][nextX] = nextDistance
            toCheck.add(Day10Coordinates(nextX, nextY))
        }
    }
    return distances
}

private fun countInstructionsInBroadcastMode(
    map: List<String>,
    robots: List<Day10Coordinates>,
    distances: Array<IntArray>,
): Int {
    data class SearchNode(val robots: List<Day10Coordinates>, val instructions: Int, val remainingLowerBound: Int)

    if (robots.isEmpty()) return 0

    // One broadcast can move every robot by one tile.
    fun List<Day10Coordinates>.remainingLowerBound(): Int = maxOf { (x, y) -> distances[y][x] }

    val toCheck = PriorityQueue(
        compareBy<SearchNode> { it.instructions + it.remainingLowerBound }
            .thenByDescending { it.instructions }
    )
    val bestInstructions = mutableMapOf(robots to 0)
    toCheck.add(SearchNode(robots, 0, robots.remainingLowerBound()))

    while (toCheck.isNotEmpty()) {
        val node = toCheck.poll()
        if (node.instructions != bestInstructions[node.robots]) continue
        if (node.remainingLowerBound == 0) return node.instructions

        val nextInstructions = node.instructions + 1
        for ((dx, dy) in robotDirections) {
            val newRobots = node.robots.map { robot ->
                val x = robot.x + dx
                val y = robot.y + dy
                if (map.isOpen(x, y)) Day10Coordinates(x, y) else robot
            }
            if (nextInstructions >= (bestInstructions[newRobots] ?: Int.MAX_VALUE)) continue
            bestInstructions[newRobots] = nextInstructions
            toCheck.add(SearchNode(newRobots, nextInstructions, newRobots.remainingLowerBound()))
        }
    }
    throw RuntimeException("solution not found")
}
