fun main() {
    val input = readInput("day01")
    val counts = input.map { it.toInt() }.groupingBy { it }.eachCount()
    val entriesSorted = counts.entries
        .sortedByDescending { it.value }
    entriesSorted.take(3)
        .map { it.key }
        .reduce { n, acc -> n * acc }
        .println()
    entriesSorted.takeLast(3)
        .map { it.key }
        .reduce { n, acc -> n * acc }
        .println()
}
