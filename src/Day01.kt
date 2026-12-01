fun main() {
    fun List<Map.Entry<Int, Int>>.product() = fold(1) { product, entry -> product * entry.key }
    val ranked = readInput("day01")
        .groupingBy { it.toInt() }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
    ranked.take(3).product().println()
    ranked.takeLast(3).product().println()
}
