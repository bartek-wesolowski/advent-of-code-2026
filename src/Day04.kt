import kotlin.math.min

fun main() {
    val codes = readInput("day04")
    var instructions = 0
    for (code in codes) {
        instructions += findInstructionCount(code)
    }
    println(instructions)
}

private const val colors = "roygbv"

private fun findInstructionCount(code: String, pattern: String = "", startIndex: Int = 0): Int {
    println(pattern)
    if (startIndex == code.length) return code.length
    val color = code[startIndex]
    if (color != '?') {
        val newPattern = pattern + color
        if (code.matches(newPattern, startIndex + 1)) {
            return newPattern.length
        }
        return findInstructionCount(code, newPattern, startIndex + 1)
    } else {
        var minInstructions = Integer.MAX_VALUE
        for (candidateColor in colors) {
            val newPattern = pattern + candidateColor
            if (code.matches(newPattern, startIndex + 1)) {
                return newPattern.length
            } else {
                val instructions = findInstructionCount(code, newPattern, startIndex + 1)
                if (instructions < minInstructions) minInstructions = instructions
            }
        }
        return minInstructions
    }
}

private fun String.matches(pattern: String, startIndex: Int): Boolean {
    if (startIndex == length) return true
    for (i in startIndex..lastIndex) {
        if (this[i] == '?') continue
        if (this[i] != pattern[i % pattern.length]) return false
    }
    return true
}
