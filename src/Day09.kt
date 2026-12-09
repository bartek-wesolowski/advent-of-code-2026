private data class Day09Coordinates(val x: Int, val y: Int)

private const val UP = 1
private const val RIGHT = 2
private const val DOWN = 4
private const val LEFT = 8

private enum class Day09Direction(val dx: Int, val dy: Int, val bit: Int, val oppositeBit: Int) {
    NORTH(0, -1, UP, DOWN),
    EAST(1, 0, RIGHT, LEFT),
    SOUTH(0, 1, DOWN, UP),
    WEST(-1, 0, LEFT, RIGHT),
}

private val pipeConnections = mapOf(
    '|' to (UP or DOWN),
    '-' to (LEFT or RIGHT),
    'F' to (DOWN or RIGHT),
    '7' to (DOWN or LEFT),
    'L' to (UP or RIGHT),
    'J' to (UP or LEFT),
)

fun main() {
    val board = readInput("day09").map { it.toCharArray() }
    println(calculateCost(repairTraces(board.map { it.copyOf() })))
    println(calculateCost(repairLoop(board)))
}

private fun repairTraces(board: List<CharArray>): List<CharArray> {
    val maxX = board[0].lastIndex
    val maxY = board.lastIndex
    val toCheck = mutableSetOf<Day09Coordinates>()
    if (board[0][0] == '.') toCheck.add(Day09Coordinates(0, 0))
    if (board[0][maxX] == '.') toCheck.add(Day09Coordinates(maxX, 0))
    if (board[maxY][0] == '.') toCheck.add(Day09Coordinates(0, maxY))
    if (board[maxY][maxX] == '.') toCheck.add(Day09Coordinates(maxX, maxY))
    for (x in 0..maxX) {
        for (y in 0..maxY) {
            if (board[y][x] != '.') {
                board.enqueueDamagedNeighbors(x, y, toCheck)
            }
        }
    }
    while (toCheck.isNotEmpty()) {
        val position = toCheck.first()
        val (x, y) = position
        toCheck.remove(position)
        val pipe = board.findPipe(x, y) ?: continue
        board[y][x] = pipe
        board.enqueueDamagedNeighbors(x, y, toCheck)
    }
    return board
}

private fun List<CharArray>.findPipe(x: Int, y: Int): Char? {
    var required = 0
    var blocked = 0
    for (direction in Day09Direction.entries) {
        val neighbor = getOrNull(y + direction.dy)?.getOrNull(x + direction.dx) ?: '#'
        if (neighbor == '.') continue

        val connections = pipeConnections[neighbor] ?: 0
        if ((connections and direction.oppositeBit) != 0) {
            required = required or direction.bit
        } else {
            blocked = blocked or direction.bit
        }
    }
    return pipeConnections.entries.singleOrNull { (_, connections) ->
        (connections and required) == required && (connections and blocked) == 0
    }?.key
}

private fun List<CharArray>.enqueueDamagedNeighbors(x: Int, y: Int, toCheck: MutableSet<Day09Coordinates>) {
    val row = this[y]
    if (x > 0 && row[x - 1] == '.') toCheck.add(Day09Coordinates(x - 1, y))
    if (x < row.lastIndex && row[x + 1] == '.') toCheck.add(Day09Coordinates(x + 1, y))
    if (y > 0 && this[y - 1][x] == '.') toCheck.add(Day09Coordinates(x, y - 1))
    if (y < lastIndex && this[y + 1][x] == '.') toCheck.add(Day09Coordinates(x, y + 1))
}

private enum class TraceConnection { UNKNOWN, CONFIRMED, BLOCKED }

private class TraceEdge(
    val from: Int,
    val to: Int,
    val direction: Day09Direction,
    var connection: TraceConnection,
) {
    fun otherEnd(tile: Int) = if (tile == from) to else from
}

private fun repairLoop(board: List<CharArray>): List<CharArray> {
    val width = board[0].size
    val traceTiles = mutableListOf<Int>()
    val edges = mutableListOf<TraceEdge>()
    val neighbors = Array(width * board.size) { mutableListOf<TraceEdge>() }
    val edgeDirections = listOf(Day09Direction.EAST, Day09Direction.SOUTH)
    for (y in board.indices) {
        for (x in board[y].indices) {
            val tile = board[y][x]
            if (tile == '#') continue
            val from = y * width + x
            traceTiles.add(from)
            for (direction in edgeDirections) {
                val nextX = x + direction.dx
                val nextY = y + direction.dy
                val nextTile = board.getOrNull(nextY)?.getOrNull(nextX) ?: continue
                if (nextTile == '#') continue

                val fromMask = pipeConnections[tile]
                val toMask = pipeConnections[nextTile]
                val fromConnects = fromMask?.let { (it and direction.bit) != 0 }
                val toConnects = toMask?.let { (it and direction.oppositeBit) != 0 }
                check(fromConnects == null || toConnects == null || fromConnects == toConnects)
                val connection = when (fromConnects ?: toConnects) {
                    true -> TraceConnection.CONFIRMED
                    false -> TraceConnection.BLOCKED
                    null -> TraceConnection.UNKNOWN
                }
                val to = nextY * width + nextX
                val edge = TraceEdge(from, to, direction, connection)
                edges.add(edge)
                neighbors[from].add(edge)
                neighbors[to].add(edge)
            }
        }
    }

    val toCheck = ArrayDeque(traceTiles)
    while (true) {
        while (toCheck.isNotEmpty()) {
            val tile = toCheck.removeFirst()
            val confirmed = neighbors[tile].count { it.connection == TraceConnection.CONFIRMED }
            val unknown = neighbors[tile].filter { it.connection == TraceConnection.UNKNOWN }
            check(confirmed <= 2 && confirmed + unknown.size >= 2) { "Invalid trace at tile $tile" }
            val connection = when {
                confirmed == 2 -> TraceConnection.BLOCKED
                confirmed + unknown.size == 2 -> TraceConnection.CONFIRMED
                else -> continue
            }
            for (edge in unknown) {
                edge.connection = connection
                toCheck.addLast(edge.otherEnd(tile))
            }
        }

        val components = traceComponents(traceTiles, neighbors)
        val firstComponent = components[traceTiles.first()]
        val wholeBoard = traceTiles.all { components[it] == firstComponent }
        if (wholeBoard && edges.none { it.connection == TraceConnection.UNKNOWN }) break

        // Adding an edge within a confirmed component would close that loop.
        for (edge in edges) {
            if (!wholeBoard && edge.connection == TraceConnection.UNKNOWN &&
                components[edge.from] == components[edge.to]
            ) {
                edge.connection = TraceConnection.BLOCKED
                toCheck.addLast(edge.from)
                toCheck.addLast(edge.to)
            }
        }
        check(toCheck.isNotEmpty()) { "Could not deduce one loop covering every trace" }
    }

    val pipeByMask = pipeConnections.entries.associate { (pipe, mask) -> mask to pipe }
    for (tile in traceTiles) {
        val y = tile / width
        val x = tile % width
        var mask = 0
        for (edge in neighbors[tile]) {
            if (edge.connection == TraceConnection.CONFIRMED) {
                val bit = if (tile == edge.from) edge.direction.bit else edge.direction.oppositeBit
                mask = mask or bit
            }
        }
        val pipe = pipeByMask.getValue(mask)
        check(board[y][x] == '.' || board[y][x] == pipe)
        board[y][x] = pipe
    }
    return board
}

private fun traceComponents(
    traceTiles: List<Int>,
    neighbors: Array<MutableList<TraceEdge>>,
): IntArray {
    val components = IntArray(neighbors.size) { -1 }
    val queue = ArrayDeque<Int>()
    for (start in traceTiles) {
        if (components[start] != -1) continue
        components[start] = start
        queue.addLast(start)
        while (queue.isNotEmpty()) {
            val tile = queue.removeFirst()
            for (edge in neighbors[tile]) {
                if (edge.connection != TraceConnection.CONFIRMED) continue
                val next = edge.otherEnd(tile)
                if (components[next] != -1) continue
                components[next] = start
                queue.addLast(next)
            }
        }
    }
    return components
}

private fun calculateCost(board: List<CharArray>): Long {
    val baseCost = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13,
    )
    var cost = 0L
    for (x in board[0].indices) {
        for (y in board.indices) {
            val cell = board[y][x]
            if (cell == '#' || cell == '.') continue
            cost += baseCost.getValue(cell) * (1 + y + 1000 * x)
        }
    }
    return cost
}
