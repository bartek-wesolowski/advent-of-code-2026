import java.lang.Math.addExact
import java.lang.Math.divideExact
import java.lang.Math.multiplyExact
import java.lang.Math.subtractExact
import java.util.TreeMap

// Point names are nonempty. This column sorts before every point, so it remains after elimination.
private const val RESULT_COLUMN = ""

fun main() {
    val solver = SparseElimination()
    readInput("day07").forEach(solver::addClue)
    val coordinates = listOf(solver.coordinates("SHOVEL"), solver.coordinates("X"))
    coordinates.forEach { println(it) }
}

private class SparseElimination {
    private val pivots = mutableMapOf<String, Equation>()

    fun addClue(line: String) {
        val pointEnd = line.indexOf(" is ")
        require(pointEnd > 0) { "Invalid clue: $line" }
        val point = line.substring(0, pointEnd)
        val start = pointEnd + 4
        val row = when {
            line.startsWith("at ", start) -> readCoordinates(line, start + 3, line.length).apply {
                addCoefficient(point, 1)
            }
            line.startsWith("between ", start) -> {
                val left = start + 8
                val and = line.indexOf(" and ", left)
                require(and > left) { "Invalid clue: $line" }
                Equation().apply {
                    addCoefficient(point, 2)
                    addCoefficient(line.substring(left, and), -1)
                    addCoefficient(line.substring(and + 5), -1)
                }
            }
            else -> {
                val from = line.indexOf(" from ", start)
                require(from > start) { "Invalid clue: $line" }
                readCoordinates(line, start, from).apply {
                    addCoefficient(point, 1)
                    addCoefficient(line.substring(from + 6), -1)
                }
            }
        }
        add(row)
    }

    private fun readCoordinates(line: String, start: Int, end: Int): Equation {
        val comma = line.indexOf(',', start)
        require(comma in start until end) { "Invalid clue: $line" }
        return Equation(Integer.parseInt(line, start, comma, 10), Integer.parseInt(line, comma + 1, end, 10))
    }

    private fun add(row: Equation) {
        while (true) {
            val column = row.leadingColumn()
            if (column == null) {
                check(row.x == 0 && row.y == 0) { "Inconsistent clues" }
                return
            }

            val pivot = pivots[column]
            if (pivot == null) {
                pivots[column] = row
                return
            }
            row.eliminate(column, pivot)
        }
    }

    fun coordinates(point: String): String? {
        // Start with result - point = 0. Eliminate point names until only result remains.
        val query = Equation().apply {
            addCoefficient(point, -1)
            addCoefficient(RESULT_COLUMN, 1)
        }
        while (true) {
            val column = checkNotNull(query.leadingColumn())
            if (column == RESULT_COLUMN) {
                val divisor = query.coefficient(column)
                val x = formatFraction(query.x, divisor)
                val y = formatFraction(query.y, divisor)
                return "$x,$y"
            }

            // A free variable here can't be canceled by rows with smaller leading columns.
            val pivot = pivots[column] ?: return null
            query.eliminate(column, pivot)
        }
    }
}

// The same coefficients apply to x and y, so each row carries both right-hand sides.
private class Equation(x: Int = 0, y: Int = 0) {
    private val coefficients = TreeMap<String, Int>()
    var x = x
        private set
    var y = y
        private set

    fun leadingColumn(): String? = if (coefficients.isEmpty()) null else coefficients.lastKey()

    fun coefficient(column: String): Int = coefficients.getValue(column)

    fun eliminate(column: String, pivot: Equation) {
        // Cross-multiply to cancel the column while keeping every coefficient integral.
        val current = coefficients.remove(column) ?: error("Missing leading column")
        val leading = pivot.coefficient(column)
        val commonFactor = gcd(current, leading)
        val rowMultiplier = divideExact(leading, commonFactor)
        val pivotMultiplier = divideExact(current, commonFactor)

        if (rowMultiplier != 1) {
            coefficients.replaceAll { _, value -> multiplyExact(value, rowMultiplier) }
        }
        for ((name, value) in pivot.coefficients) {
            if (name != column) {
                val difference = subtractScaled(coefficients.getOrDefault(name, 0), value, pivotMultiplier)
                setCoefficient(name, difference)
            }
        }
        x = subtractScaled(multiplyExact(x, rowMultiplier), pivot.x, pivotMultiplier)
        y = subtractScaled(multiplyExact(y, rowMultiplier), pivot.y, pivotMultiplier)

        // Divide out common factors to keep intermediate integers small.
        var divisor = gcd(x, y)
        for (value in coefficients.values) {
            if (divisor == 1) break
            divisor = gcd(divisor, value)
        }
        if (divisor != 0 && divisor != 1) {
            coefficients.replaceAll { _, value -> divideExact(value, divisor) }
            x = divideExact(x, divisor)
            y = divideExact(y, divisor)
        }
    }

    fun addCoefficient(column: String, amount: Int) {
        setCoefficient(column, addExact(coefficients.getOrDefault(column, 0), amount))
    }

    private fun setCoefficient(column: String, value: Int) {
        if (value == 0) {
            coefficients.remove(column)
        } else {
            coefficients[column] = value
        }
    }
}

private fun subtractScaled(value: Int, term: Int, factor: Int): Int =
    if (factor == -1) addExact(value, term) else subtractExact(value, multiplyExact(term, factor))

private fun gcd(left: Int, right: Int): Int {
    // Work with negative magnitudes so Int.MIN_VALUE is representable.
    var a = if (left > 0) -left else left
    var b = if (right > 0) -right else right
    while (b != 0) {
        val remainder = a % b
        a = b
        b = remainder
    }
    return if (a == Int.MIN_VALUE) a else -a
}

private fun formatFraction(numerator: Int, denominator: Int): String {
    val commonFactor = gcd(numerator, denominator)
    val factor = if (denominator < 0 && commonFactor > 0) -commonFactor else commonFactor
    val reducedNumerator = divideExact(numerator, factor)
    val reducedDenominator = divideExact(denominator, factor)
    return if (reducedDenominator == 1) reducedNumerator.toString() else "$reducedNumerator/$reducedDenominator"
}
