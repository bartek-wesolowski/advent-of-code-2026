fun main() {
    val graph = createGraph(readInput("day06"))
    var nodeWithShortestPaths = 0
    var shortestLongestPath = Int.MAX_VALUE
    for (node in graph.keys) {
        val toCheck = ArrayDeque(graph.getValue(node).map { it to 1 })
        val checkedOrPending = mutableSetOf(node)
        var longestPath = 0
        while (toCheck.isNotEmpty()) {
            val (neighbor, distance) = toCheck.removeFirst()
            if (distance > longestPath) longestPath = distance
            for (neighbor2 in graph.getValue(neighbor)) {
                if (neighbor2 in checkedOrPending) continue
                toCheck.add(neighbor2 to distance + 1)
                checkedOrPending.add(neighbor2)
            }
        }
        if (longestPath < shortestLongestPath) {
            shortestLongestPath = longestPath
            nodeWithShortestPaths = node
        }
    }
    println(nodeWithShortestPaths)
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