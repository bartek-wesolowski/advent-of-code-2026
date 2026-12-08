import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
    val seed = "cnksbfmp"
    val start = 1315L
    val length = 16
    println(findWord(seed, start, length))
    println(findWord(seed, start + 100_000_000_000_000L, length))
}

private fun findWord(seed: String, start: Long, length: Int) = buildString(length) {
    for (index in start until start + length) {
        append(findLetter(seed, index))
    }
}

private tailrec fun findLetter(seed: String, index: Long): Char {
    if (index <= seed.length) return seed[index.toInt() - 1]

    val beyondSeed = index - seed.length
    val step = ceil((sqrt(1 + 8.0 * beyondSeed) - 1) / 2).toLong()
    val blockEnd = seed.length + step * (step + 1) / 2

    val sourceIndex = step + (blockEnd - index)
    return findLetter(seed, sourceIndex)
}
