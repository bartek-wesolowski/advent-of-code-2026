import java.util.PriorityQueue
import kotlin.math.abs

fun main() {
    var part1 = 1L
    var part2 = 1L
    for (region in 1..5) {
        val map = readInput("day10_region$region")
        part1 *= countInstructions(map)
        part2 *= countInstructionsInBroadcastMode(map)
    }
    println(part1)
    println(part2)
}

private fun countInstructions(map: List<String>): Int {
    data class SearchNode(val x: Int, val y: Int, val instructions: Int)

    val toCheck = ArrayDeque<SearchNode>()
    val shelters = Array(map.size) { BooleanArray(map[0].length) }
    for (y in map.indices) {
        for (x in map[0].indices) {
            if (map[y][x] == '@') {
                toCheck.add(SearchNode(x, y, 0))
            } else if (map[y][x] == 'S') {
                shelters[y][x] = true
            }
        }
    }
    var instructions = 0
    val checked = Array(map.size) { BooleanArray(map[0].length) }
    while (toCheck.isNotEmpty()) {
        val node = toCheck.removeFirst()
        checked[node.y][node.x] = true
        if (shelters[node.y][node.x]) {
            instructions += node.instructions
        } else {
            for (dy in -1..1 step 2) {
                if (!checked[node.y + dy][node.x] && map[node.y + dy][node.x] != '#') {
                    toCheck.add(SearchNode(node.x, node.y + dy, node.instructions + 1))
                }
            }
            for (dx in -1..1 step 2) {
                if (!checked[node.y][node.x + dx] && map[node.y][node.x + dx] != '#') {
                    toCheck.add(SearchNode(node.x + dx, node.y, node.instructions + 1))
                }
            }
        }
    }
    return instructions
}

private fun countInstructionsInBroadcastMode(map: List<String>): Int {
    data class Coordinates(val x: Int, val y: Int)
    data class SearchNode(val robots: List<Coordinates>, val instructions: Int, val remainingLowerBound: Int)

    val robots = mutableListOf<Coordinates>()
    val shelters = mutableSetOf<Coordinates>()
    for (y in map.indices) {
        for (x in map[0].indices) {
            if (map[y][x] == '@') {
                robots.add(Coordinates(x, y))
            } else if (map[y][x] == 'S') {
                shelters.add(Coordinates(x, y))
            }
        }
    }
    if (robots.isEmpty()) return 0

    fun List<Coordinates>.remainingLowerBound(): Int = maxOf { robot ->
        shelters.minOf { shelter -> abs(robot.x - shelter.x) + abs(robot.y - shelter.y) }
    }

    val directions = listOf(Coordinates(0, -1), Coordinates(0, 1), Coordinates(-1, 0), Coordinates(1, 0))
    val toCheck = PriorityQueue<SearchNode>(compareBy { it.instructions + it.remainingLowerBound })
    val bestInstructions = mutableMapOf<List<Coordinates>, Int>(robots to 0)
    toCheck.add(SearchNode(robots, 0, robots.remainingLowerBound()))

    while (toCheck.isNotEmpty()) {
        val node = toCheck.poll()
        if (node.instructions != bestInstructions[node.robots]) continue
        if (node.remainingLowerBound == 0) return node.instructions

        val nextInstructions = node.instructions + 1
        for ((dx, dy) in directions) {
            val newRobots = node.robots.map { robot ->
                val x = robot.x + dx
                val y = robot.y + dy
                if (map[y][x] == '#') robot else Coordinates(x, y)
            }
            if (nextInstructions >= (bestInstructions[newRobots] ?: Int.MAX_VALUE)) continue
            bestInstructions[newRobots] = nextInstructions
            toCheck.add(SearchNode(newRobots, nextInstructions, newRobots.remainingLowerBound()))
        }
    }
    throw RuntimeException("solution not found")
}
