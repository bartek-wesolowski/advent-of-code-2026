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
    var reachableNumbers = setOf(0)
    repeat(3) {
        val newReachableNumbers = reachableNumbers.toMutableSet()
        for (number in reachableNumbers) {
            for (button in buttons) {
                newReachableNumbers.add(button.apply(number))
            }
        }
        reachableNumbers = newReachableNumbers
    }
    println(reachableNumbers.sum())
}

private fun parseButtons(buttonsString: String): List<Button> {
    return buttonsString.split(' ').map { buttonString ->
        when {
            buttonString.length == 3 -> AddDigit(buttonString.substring(1, 2).toInt())
            buttonString.contains('*') -> Multiply(buttonString.substring(2, 3).toInt())
            buttonString.contains('/') -> Divide(buttonString.substring(2, 3).toInt())
            buttonString.contains("->") -> ReplaceDigit(
                buttonString.substring(1, 2)[0],
                buttonString.substring(4, 5)[0]
            )
            buttonString == "[oct]" -> Octal
            buttonString == "[bksp]" -> Backspace
            else -> throw IllegalArgumentException("Unknown button: $buttonString")
        }
    }
}
