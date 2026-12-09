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
    println(calculateCost(board))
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
