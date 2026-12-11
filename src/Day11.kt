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
    var possibleValues = listOf(2026L..2026L)
    for (expression in expressions.asReversed()) {
        possibleValues = possibleValues.flatMap(expression::preimages).mergeRanges()
    }
    println(possibleValues.sumOf { it.last - it.first + 1 })
}

private fun Expression.preimages(output: LongRange): List<LongRange> {
    val executed = when (operand1) {
        Acc if operand2 is Value -> when (operation) {
            Operation.ADD -> (output.first - operand2.value)..(output.last - operand2.value)
            Operation.SUBTRACT -> (output.first + operand2.value)..(output.last + operand2.value)
        }
        is Value if operand2 == Acc -> when (operation) {
            Operation.ADD -> (output.first - operand1.value)..(output.last - operand1.value)
            Operation.SUBTRACT -> (operand1.value - output.last)..(operand1.value - output.first)
        }

        else -> error("Expected one accumulator and one constant")
    }
    return buildList {
        // The condition applies to the accumulator before the instruction.
        when (val test = condition) {
            null -> add(executed)
            is LessThan -> {
                if (executed.first < test.value) {
                    add(executed.first..minOf(executed.last, test.value - 1))
                }
                if (output.last >= test.value) {
                    add(maxOf(output.first, test.value)..output.last)
                }
            }
            is GreaterThan -> {
                if (executed.last > test.value) {
                    add(maxOf(executed.first, test.value + 1)..executed.last)
                }
                if (output.first <= test.value) {
                    add(output.first..minOf(output.last, test.value))
                }
            }
        }
    }
}

private fun List<LongRange>.mergeRanges(): List<LongRange> {
    if (size < 2) return this
    val sorted = sortedBy { it.first }
    return buildList {
        var merged = sorted.first()
        for (index in 1 until sorted.size) {
            val next = sorted[index]
            if (next.first <= merged.last || next.first - 1 == merged.last) {
                merged = merged.first..maxOf(merged.last, next.last)
            } else {
                add(merged)
                merged = next
            }
        }
        add(merged)
    }
}
