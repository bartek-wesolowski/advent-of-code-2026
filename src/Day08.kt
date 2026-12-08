import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
    val seed = "cnksbfmp"
    val start = 1315L
    val length = 16
    println(findWord(seed, start, length))
    println(findWord(seed, start + 100_000_000_000_000L, length))
}

private fun findWord(seed: String, start: Long, length: Int): CharSequence {
    val word = StringBuilder()
    for (i in start until start + length) {
        word.append(findLetter(seed, i))
    }
    return word
}

private fun findLetter(seed: String, index: Long): Char {
    return if (index <= seed.length.toLong()) {
        seed[index.toInt() - 1]
    } else {
        val step = ceil((-1 + sqrt(1 + 8.0 * (index - seed.length))) / 2).toLong()
        val previousStepEnd = seed.length + step * (step - 1) / 2
        val newIndex =  step + step - 1 - (index - previousStepEnd - 1)
        require(newIndex > 0L)
        findLetter(seed, newIndex)
    }
}
