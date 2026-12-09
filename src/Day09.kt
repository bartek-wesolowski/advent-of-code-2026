private data class Day09Coordinates(val x: Int, val y: Int)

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
                toCheck.addAll(board.damageTraceNeighbours(x, y))
            }
        }
    }
    while (toCheck.isNotEmpty()) {
        val position = toCheck.first()
        val (x, y) = position
        toCheck.remove(position)
        if (y in 1..<maxY && board[y - 1][x].hasDownConnection() && board[y + 1][x].hasUpConnection()) {
            board[y][x] = '|'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (x in 1..<maxX && board[y][x - 1].hasRightConnection() && board[y][x + 1].hasLeftConnection()) {
            board[y][x] = '-'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (y > 0 && x > 0 && board[y - 1][x].hasDownConnection() && board[y][x - 1].hasRightConnection()) {
            board[y][x] = 'J'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (y > 0 && x < maxX && board[y - 1][x].hasDownConnection() && board[y][x + 1].hasLeftConnection()) {
            board[y][x] = 'L'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (y < maxY && x > 0 && board[y + 1][x].hasUpConnection() && board[y][x - 1].hasRightConnection()) {
            board[y][x] = '7'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (y < maxY && x < maxX && board[y + 1][x].hasUpConnection() && board[y][x + 1].hasLeftConnection()) {
            board[y][x] = 'F'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isLeftBlocked(x, y) && board.isRightBlocked(x, y)) {
            board[y][x] = '|'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isUpBlocked(x, y) && board.isDownBlocked(x, y)) {
            board[y][x] = '-'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isUpBlocked(x, y) && board.isLeftBlocked(x, y)) {
            board[y][x] = 'F'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isUpBlocked(x, y) && board.isRightBlocked(x, y)) {
            board[y][x] = '7'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isDownBlocked(x, y) && board.isLeftBlocked(x, y)) {
            board[y][x] = 'L'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        } else if (board.isDownBlocked(x, y) && board.isRightBlocked(x, y)) {
            board[y][x] = 'J'
            toCheck.addAll(board.damageTraceNeighbours(x, y))
        }
    }
    board.forEach { println(it) }
    println(calculateCost(board))
}

private fun Char.hasDownConnection() = this == '|' || this == 'F' || this == '7'
private fun Char.hasUpConnection() = this == '|' || this == 'L' || this == 'J'
private fun Char.hasLeftConnection() = this == '-' || this == '7' || this == 'J'
private fun Char.hasRightConnection() = this == '-' || this == 'F' || this == 'L'

private fun List<CharArray>.isUpBlocked(x: Int, y: Int) = y == 0 || (this[y - 1][x] != '.' && !this[y-1][x].hasDownConnection())
private fun List<CharArray>.isDownBlocked(x: Int, y: Int) = y == lastIndex || (this[y + 1][x] != '.' && !this[y + 1][x].hasUpConnection())
private fun List<CharArray>.isLeftBlocked(x: Int, y: Int) = x == 0 || (this[y][x - 1] != '.' && !this[y][x - 1].hasRightConnection())
private fun List<CharArray>.isRightBlocked(x: Int, y: Int) = x == this[0].lastIndex || (this[y][x + 1] != '.' && !this[y][x + 1].hasLeftConnection())

private fun List<CharArray>.damageTraceNeighbours(x: Int, y: Int): Sequence<Day09Coordinates> = sequence {
    val maxX = this@damageTraceNeighbours[0].lastIndex
    val maxY = this@damageTraceNeighbours.lastIndex
    for (xx in x - 1..x + 1 step 2) {
        if (xx !in 0..maxX) continue
        if (this@damageTraceNeighbours[y][xx] == '.') yield(Day09Coordinates(xx, y))
    }
    for (yy in y - 1..y + 1 step 2) {
        if (yy !in 0..maxY) continue
        if (this@damageTraceNeighbours[yy][x] == '.') yield(Day09Coordinates(x, yy))
    }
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
