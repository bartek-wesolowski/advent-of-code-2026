fun main() {
    val waypointOrder = "roygbv"
    val lapLength = waypointOrder.length
    val program = readInput("day02").single()

    var currentWaypoint = 0
    var distance = 0
    var lowestNonRedRank = lapLength
    for (instruction in program) {
        val nextWaypoint = waypointOrder.indexOf(instruction)
        require(nextWaypoint >= 0) { "Unknown waypoint: $instruction" }
        val diff = nextWaypoint - currentWaypoint
        distance += if (diff > 0) diff else lapLength + diff
        currentWaypoint = nextWaypoint
        if (nextWaypoint > 0) {
            lowestNonRedRank = minOf(lowestNonRedRank, nextWaypoint)
        }
    }
    distance.println()
    val maximumDistance = program.length * lapLength - (lapLength - lowestNonRedRank)
    maximumDistance.println()
}
