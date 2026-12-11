private sealed interface Operand
private data object Acc : Operand
private data class Value(val value: Long): Operand
private enum class Operation { ADD, SUBTRACT }
private sealed interface Condition {
    fun check(acc: Long): Boolean
}
private data class LessThan(val value: Long): Condition {
    override fun check(acc: Long) = acc < value
}
private data class GreaterThan(val value: Long): Condition {
    override fun check(acc: Long) = acc > value
}

private data class Expression(
    val operand1: Operand,
    val operand2: Operand,
    val operation: Operation,
    val condition: Condition?,
)

fun main() {
    val expressions = readInput("day11").map { line ->
        val expressionString = line.substring(6)
        val operationIndex = expressionString.indexOf(' ') + 1
        val operand1 = if (expressionString[0] == 'a') Acc else Value(expressionString.substring(0, operationIndex - 1).toLong())
        val operand2 = if (expressionString[operationIndex + 2] == 'a') {
            Acc
        } else {
            val spaceIndex = expressionString.indexOf(' ', operationIndex + 2)
            val endIndex = if (spaceIndex >= 0) spaceIndex else expressionString.length
            Value(expressionString.substring(operationIndex + 2, endIndex).toLong())
        }
        val operation = if (expressionString[operationIndex] == '+') Operation.ADD else Operation.SUBTRACT
        val condition = when {
            '<' in line -> LessThan(line.substring(line.indexOf('<') + 2).toLong())
            '>' in line -> GreaterThan(line.substring(line.indexOf('>') + 2).toLong())
            else -> null
        }
        Expression(operand1, operand2, operation, condition)
    }
    var acc = 2026L
    for ((operand1, operand2, operation, condition) in expressions) {
        if (condition?.check(acc) == false) continue
        val operand1Value = if (operand1 is Value) operand1.value else acc
        val operand2Value = if (operand2 is Value) operand2.value else acc
        acc = when (operation) {
            Operation.ADD -> operand1Value + operand2Value
            Operation.SUBTRACT -> operand1Value - operand2Value
        }
    }
    println(acc)
}