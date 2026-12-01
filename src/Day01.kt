fun main() {
    val ranked = readInput("day01")
        .groupingBy { it.toInt() }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }
    ranked.take(3).reduce(Int::times).println()
    ranked.takeLast(3).reduce(Int::times).println()
}
