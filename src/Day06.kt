import gridUtils.*
import kotlin.math.roundToInt
import kotlin.math.sqrt

fun main() {
    fun parseInput(input: String): Map<Int, Set<Int>> {
        val map = mutableMapOf<Int, Set<Int>>()

        input
            .lines()
            .forEach { line ->
                val (idString, edges) = line.split("-")
                val id = idString.toInt()

                edges.split(",").map { it.toInt() }.forEach { edge ->
                    val forwardSet = map[id]?.toMutableSet() ?: mutableSetOf()
                    forwardSet += edge
                    map[id] = forwardSet

                    val backwardSet = map[edge]?.toMutableSet() ?: mutableSetOf()
                    backwardSet += id
                    map[edge] = backwardSet
                }
            }

        return map.toMap()
    }

    fun makeGrid(graph: Map<Int, Set<Int>>): Array<Array<Int>> {
        val side = sqrt(graph.size.toDouble()).roundToInt()
        val size = Size2D(side, side)
        val grid = size.newGridOf { 0 }

        val corner = graph.entries.first { it.value.size == 2 }.key
        grid[0][0] = corner
        grid[0][1] = graph.getValue(corner).first()

        size.forEach { position ->
            if (position.row == 0 && position.col <= 1) return@forEach

            grid[position] = when {
                position.row == 0 -> {
                    val prev = grid[position.left()]
                    val prev2 = grid[position.left().left()]
                    graph.getValue(prev).first { it != prev2 && graph.getValue(it).size < 4 }
                }
                position.col == 0 -> {
                    val prev = grid[position.up()]
                    val prev2 = if (position.row >= 2) grid[position.up().up()] else grid[0][1]
                    graph.getValue(prev).first { it != prev2 && graph.getValue(it).size < 4 }
                }
                else -> {
                    val up = grid[position.up()]
                    val left = grid[position.left()]
                    val upLeft = grid[position.up().left()]
                    val leftNeighbors = graph.getValue(left)
                    graph.getValue(up).first { it != upLeft && it in leftNeighbors }
                }
            }
        }

        return grid
    }

    fun part1(input: String): Int {
        val graph = parseInput(input)
        val grid = makeGrid(graph)

        val size = grid.size2D
        val middle = Position2D(size.rows / 2, size.cols / 2)

        return grid[middle]
    }

    fun part2(
        input: String,

        targetId: Int,
        ap1: Position2D,
        ap2: Position2D,
        ap3: Position2D,
    ): String {
        val graph = parseInput(input)
        val grid = makeGrid(graph)
        val gridPositions = grid.size2D.associateBy { position -> grid[position] }

        val gp1 = gridPositions.getValue(1)
        val gp2 = gridPositions.getValue(2)
        val gp3 = gridPositions.getValue(3)
        val gpTarget = gridPositions.getValue(targetId)

        // 2. Grid step differences relative to light 1
        val dr2 = gp2.row - gp1.row
        val dc2 = gp2.col - gp1.col
        val dr3 = gp3.row - gp1.row
        val dc3 = gp3.col - gp1.col

        // Airfield coordinate differences relative to light 1
        val dx2 = ap2.row - ap1.row
        val dy2 = ap2.col - ap1.col
        val dx3 = ap3.row - ap1.row
        val dy3 = ap3.col - ap1.col

        // 3. Solve for how much 1 row-step and 1 col-step move in airfield coordinates
        val det = dr2 * dc3 - dc2 * dr3
        val rowStepX = (dx2 * dc3 - dc2 * dx3).toDouble() / det
        val rowStepY = (dy2 * dc3 - dc2 * dy3).toDouble() / det
        val colStepX = (dr2 * dx3 - dx2 * dr3).toDouble() / det
        val colStepY = (dr2 * dy3 - dy2 * dr3).toDouble() / det

        // 4. Walk from light 1 to targetId using those steps
        val drTarget = gpTarget.row - gp1.row
        val dcTarget = gpTarget.col - gp1.col

        val finalX = (ap1.row + drTarget * rowStepX + dcTarget * colStepX).roundToInt()
        val finalY = (ap1.col + drTarget * rowStepY + dcTarget * colStepY).roundToInt()

        return "$finalX,$finalY"
    }

    val testInput = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent()
    val input = readInput("Day06")

    println("Part 1 test")
    printTimedResult(expectedValue = 6) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day06_part1_result").toInt()) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = "12,22") {
        part2(
            input = testInput,
            targetId = 7,
            ap1 = Position2D(11, 20),
            ap2 = Position2D(10, 22),
            ap3 = Position2D(12, 20)
        )
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day06_part2_result")) {
        part2(
            input = input,
            targetId = 2026,
            ap1 = Position2D(47, 30),
            ap2 = Position2D(29, 59),
            ap3 = Position2D(56, 35)
        )
    }
}
