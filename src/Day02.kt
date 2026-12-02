fun main() {
    val waypoints = IntArray('z' - 'a' + 1).apply {
        this['r'.code - 'a'.code] = 0
        this['o'.code - 'a'.code] = 1
        this['y'.code - 'a'.code] = 2
        this['g'.code - 'a'.code] = 3
        this['b'.code - 'a'.code] = 4
        this['v'.code - 'a'.code] = 5
    }
    fun distanceTraveled(program: String): Int {
        var currentWaypoint = 0
        var distance = 0
        for (instruction in program) {
            val nextWaypoint = waypoints[instruction.code - 'a'.code]
            val diff = nextWaypoint - currentWaypoint
            distance += if (diff > 0) diff else 6 + diff
            currentWaypoint = nextWaypoint
        }
        return distance
    }
    val program = readInput("day02").single()
    distanceTraveled(program).println()
    val sortedProgram = program
        .toList()
        .sortedByDescending { if (it == 'r') 6 else waypoints[it.code - 'a'.code] }
        .joinToString(separator = "")
    distanceTraveled(sortedProgram).println()
}
