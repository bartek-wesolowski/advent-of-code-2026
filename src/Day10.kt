private data class SearchNode(val x: Int, val y: Int, val instructions: Int)

fun main() {
    var output = 1L
    for (region in 1..5) {
        val map = readInput("day10_region$region")
        output *= countInstructions(map)
    }
    println(output)
}

private fun countInstructions(map: List<String>): Int {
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