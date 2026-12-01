fun main() {
    fun part1(input: List<String>): Int {
        val counts = input.map { it.toInt() }.groupingBy { it }.eachCount()
        val topThreeKeys = counts.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
        return topThreeKeys[0] * topThreeKeys[1] * topThreeKeys[2]
    }

    fun part2(input: List<String>): Int {
        val counts = input.map { it.toInt() }.groupingBy { it }.eachCount()
        val topThreeKeys = counts.entries
            .sortedBy { it.value }
            .take(3)
            .map { it.key }
        return topThreeKeys[0] * topThreeKeys[1] * topThreeKeys[2]
    }

    val input = readInput("day01")
    part1(input).println()
    part2(input).println()
}
