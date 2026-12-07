private data class Day07Coordinates(val x: Int, val y: Int)

private sealed interface Instruction {
    val name: String
}
private data class CoordinatesInstruction(
    override val name: String,
    val coordinates: Day07Coordinates
) : Instruction
private data class OffsetInstruction(
    override val name: String,
    val anchorName: String,
    val xOffset: Int,
    val yOffset: Int
) : Instruction
private data class BetweenInstruction(
    override val name: String,
    val anchor1Name: String,
    val anchor2Name: String,
) : Instruction

fun main() {
    val instructions = parseInstructions(readInput("day07")).groupBy { it.name }
    val shovelCoordinates = findCoordinates(instructions, "SHOVEL")
    println("${shovelCoordinates?.x},${shovelCoordinates?.y}")
}

private fun findCoordinates(
    instructions: Map<String, List<Instruction>>,
    name: String,
    coordinates: MutableMap<String, Day07Coordinates> = mutableMapOf()
): Day07Coordinates? {
    if (name in coordinates) return coordinates.getValue(name)
    for (instruction in instructions[name].orEmpty()) {
        when (instruction) {
            is CoordinatesInstruction -> {
                coordinates[name] = instruction.coordinates
                return instruction.coordinates
            }
            is OffsetInstruction -> {
                val coordinatesFound = findCoordinates(instructions, instruction.anchorName, coordinates)
                if (coordinatesFound != null) {
                    coordinates[name] = Day07Coordinates(coordinatesFound.x + instruction.xOffset, coordinatesFound.y + instruction.yOffset)
                    return coordinates[name]
                }
            }
            is BetweenInstruction -> {
                val coordinates1 = findCoordinates(instructions, instruction.anchor1Name, coordinates)
                if (coordinates1 != null) {
                    val coordinates2 = findCoordinates(instructions, instruction.anchor2Name, coordinates)
                    if (coordinates2 != null) {
                        coordinates[name] = Day07Coordinates((coordinates1.x + coordinates2.x) / 2, (coordinates1.y + coordinates2.y) / 2)
                        return coordinates[name]
                    }
                }
            }
        }
    }
    return null
}

private fun parseInstructions(lines: List<String>): List<Instruction> {
    return lines.map { line ->
        val name = line.substring(0, line.indexOf(' '))
        when {
            line.contains("at") -> {
                val commaIndex = line.indexOf(',')
                CoordinatesInstruction(
                    name,
                    Day07Coordinates(
                        Integer.parseInt(line, line.indexOf("at") + 3, commaIndex, 10),
                        Integer.parseInt(line, commaIndex + 1, line.length, 10)
                    )
                )
            }
            line.contains("from") -> {
                val commaIndex = line.indexOf(',')
                val fromIndex = line.indexOf("from")
                OffsetInstruction(
                    name,
                    line.substring(fromIndex + 5),
                    Integer.parseInt(line, line.indexOf("is") + 3, commaIndex, 10),
                    Integer.parseInt(line, commaIndex + 1, fromIndex - 1, 10)
                )
            }
            line.contains("between") -> {
                val andIndex = line.indexOf("and")
                BetweenInstruction(
                    name,
                    line.substring(line.indexOf("between") + 8, andIndex - 1),
                    line.substring(line.indexOf("and") + 4, line.length),
                )
            }
            else -> throw IllegalArgumentException(line)
        }
    }
}

