private sealed interface Button {
    fun apply(value: Int): Int
}
private data class AddDigit(val digit: Int) : Button {
    override fun apply(value: Int) = value * 10 + digit
}
private data class Multiply(val number: Int) : Button {
    override fun apply(value: Int) = value * number
}
private data class Divide(val number: Int) : Button {
    override fun apply(value: Int) = value / number
}
private data class ReplaceDigit(val originalDigit: Char, val replacementDigit: Char): Button {
    override fun apply(value: Int) = value.toString().replace(originalDigit, replacementDigit).toInt()
}
private data object Octal: Button {
    override fun apply(value: Int) = value.toString(8).toInt()
}
private data object Backspace: Button {
    override fun apply(value: Int) = value / 10
}

fun main() {
    val buttons = parseButtons(readInput("day05").single())
    val reachableNumbers = mutableSetOf(0)
    var previouslyFoundNumbers = setOf(0)
    var newlyFoundNumbers: Set<Int>
    var i = 0
    do {
        newlyFoundNumbers = mutableSetOf()
        for (number in previouslyFoundNumbers) {
            for (button in buttons) {
                val newNumber = button.apply(number)
                if (newNumber <= 9999 && newNumber !in reachableNumbers) {
                    newlyFoundNumbers.add(newNumber)
                }
            }
        }
        reachableNumbers.addAll(newlyFoundNumbers)
        previouslyFoundNumbers = newlyFoundNumbers
        if (i++ == 2) println(reachableNumbers.sum())
    } while (newlyFoundNumbers.isNotEmpty())
    println(reachableNumbers.sum())
}

private fun parseButtons(buttonsString: String): List<Button> {
    return buttonsString.split(' ').map { buttonString ->
        when {
            buttonString.length == 3 -> AddDigit(buttonString[1].digitToInt())
            buttonString.contains('*') -> Multiply(buttonString[2].digitToInt())
            buttonString.contains('/') -> Divide(buttonString[2].digitToInt())
            buttonString.contains("->") -> ReplaceDigit(
                buttonString[1],
                buttonString[4]
            )
            buttonString == "[oct]" -> Octal
            buttonString == "[bksp]" -> Backspace
            else -> throw IllegalArgumentException("Unknown button: $buttonString")
        }
    }
}
