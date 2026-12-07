import gridUtils.Direction2D
import gridUtils.Position2D

fun main() {
    fun parseCoordinate(line: String): Coordinate {
        val (id, coordinateDescription) = line.split(" is ", limit = 2)

        return when {
            coordinateDescription.contains("at") -> {
                val position = coordinateDescription
                    .removePrefix("at ")
                    .split(",", limit = 2)
                    .let { (row, col) -> Position2D(row.toInt(), col.toInt()) }

                Coordinate.Immediate(id, position)
            }
            coordinateDescription.contains("from") -> {
                val (directionString, originId) = coordinateDescription.split(" from ", limit = 2)
                val direction = directionString
                    .split(",")
                    .let { (rowOffset, colOffset) -> Direction2D(rowOffset.toInt(), colOffset.toInt()) }

                Coordinate.Direction(id, direction, originId)
            }
            coordinateDescription.contains("between") -> {
                val (first, second) = coordinateDescription
                    .removePrefix("between ")
                    .split(" and ", limit = 2)

                Coordinate.Midpoint(id, first, second)
            }
            else -> throw IllegalArgumentException(line)
        }
    }

    fun parseInput(input: String): Map<String, List<Coordinate>> {
        return input
            .lines()
            .map(::parseCoordinate)
            .groupBy { it.id }
    }

    fun Map<String, List<Coordinate>>.resolveAll(): Map<String, Position2D> {
        val allCoords = values.flatten()
        val ids = (keys + allCoords.flatMap {
            when (it) {
                is Coordinate.Immediate -> emptyList()
                is Coordinate.Direction -> listOf(it.originId)
                is Coordinate.Midpoint -> listOf(it.firstOriginId, it.secondOriginId)
            }
        }).distinct()

        val indexOf = ids.withIndex().associate { (i, id) -> id to i }
        val n = ids.size
        val m = allCoords.size

        val matrix = Array(m) { DoubleArray(n + 2) }

        allCoords.forEachIndexed { rowIdx, coord ->
            val eq = matrix[rowIdx]
            when (coord) {
                is Coordinate.Immediate -> {
                    eq[indexOf.getValue(coord.id)] = 1.0
                    eq[n] = coord.position.row.toDouble()
                    eq[n + 1] = coord.position.col.toDouble()
                }
                is Coordinate.Direction -> {
                    eq[indexOf.getValue(coord.id)] = 1.0
                    eq[indexOf.getValue(coord.originId)] = -1.0
                    eq[n] = coord.direction.rowOffset.toDouble()
                    eq[n + 1] = coord.direction.colOffset.toDouble()
                }
                is Coordinate.Midpoint -> {
                    eq[indexOf.getValue(coord.id)] = 2.0
                    eq[indexOf.getValue(coord.firstOriginId)] = -1.0
                    eq[indexOf.getValue(coord.secondOriginId)] = -1.0
                }
            }
        }

        var pivotRow = 0
        val pivotColForRow = IntArray(m) { -1 }

        for (col in 0 until n) {
            val bestRow = (pivotRow until m).maxByOrNull { kotlin.math.abs(matrix[it][col]) } ?: break
            if (kotlin.math.abs(matrix[bestRow][col]) < 1e-9) continue

            matrix[pivotRow] = matrix[bestRow].also { matrix[bestRow] = matrix[pivotRow] }

            val pivotVal = matrix[pivotRow][col]
            for (c in col..n + 1) matrix[pivotRow][c] /= pivotVal

            for (r in 0 until m) {
                if (r != pivotRow && kotlin.math.abs(matrix[r][col]) > 1e-9) {
                    val factor = matrix[r][col]
                    for (c in col..n + 1) matrix[r][c] -= factor * matrix[pivotRow][c]
                }
            }

            pivotColForRow[pivotRow] = col
            pivotRow++
        }

        return buildMap {
            for (r in 0 until pivotRow) {
                val col = pivotColForRow[r]
                val isUniquelySolved = (col + 1 until n).none { kotlin.math.abs(matrix[r][it]) > 1e-6 }
                if (isUniquelySolved) {
                    put(
                        ids[col],
                        Position2D(
                            row = kotlin.math.round(matrix[r][n]).toInt(),
                            col = kotlin.math.round(matrix[r][n + 1]).toInt()
                        )
                    )
                }
            }
        }
    }

    fun solve(input: String, lookFor: String): String {
        val resolved = parseInput(input).resolveAll()
        val position = resolved[lookFor]
            ?: throw RuntimeException("Couldn't compute $lookFor position")
        return "${position.row},${position.col}"
    }

    fun part1(input: String): String {
        return solve(input, "SHOVEL")
    }

    fun part2(input: String): String {
        return solve(input, "X")
    }

    val testInput = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent()
    val input = readInput("Day07")

    println("Part 1 test")
    printTimedResult(expectedValue = "10185,13797") {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day07_part1_result")) {
        part1(input)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day07_part2_result")) {
        part2(input)
    }
}

private sealed interface Coordinate {
    val id: String

    data class Immediate(override val id: String, val position: Position2D): Coordinate
    data class Direction(override val id: String, val direction: Direction2D, val originId: String): Coordinate
    data class Midpoint(override val id: String, val firstOriginId: String, val secondOriginId: String): Coordinate
}