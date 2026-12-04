import gridUtils.Position2D
import gridUtils.directionTo
import gridUtils.get
import gridUtils.isValid
import gridUtils.plus
import gridUtils.rotate90Clockwise
import gridUtils.size2D
import java.lang.Integer.min

fun main() {
    fun part1(input: String): Int {
        val map: Array<Array<Char>> = input
            .lines()
            .map { line ->
                line
                    .toList()
                    .toTypedArray()
            }
            .toTypedArray()

        val mapSize = map.size2D

        val squares = mutableSetOf<Pair<Position2D, Int>>()

        for(row in 0 until (mapSize.rows - 1)) {
            for(col in 0 until (mapSize.cols - 1)) {
                val position = Position2D(row, col)

                if(map[position] != '#') continue

                val maxSquareSize = min(mapSize.rows - row, mapSize.cols - col)
                if(maxSquareSize == 0) continue

                for(squareSize in 1 until maxSquareSize) {
                    val topRightCorner = Position2D(row, col + squareSize)
                    if(map[topRightCorner] != '#') continue
                    val bottomLeftCorner = Position2D(row + squareSize, col)
                    if(map[bottomLeftCorner] != '#') continue
                    val bottomRightCorner = Position2D(row + squareSize, col + squareSize)
                    if(map[bottomRightCorner] != '#') continue

                    squares += (position to squareSize)
                }
            }
        }

        return squares.size
    }

    fun part2(input: String): Int {
        val map: Array<Array<Char>> = input
            .lines()
            .map { line ->
                line
                    .toList()
                    .toTypedArray()
            }
            .toTypedArray()

        val mapSize = map.size2D

        var squaresCount = 0

        for(row in 0 until (mapSize.rows - 1)) {
            for (col in 0 until (mapSize.cols - 1)) {
                val position = Position2D(row, col)

                if(map[position] != '#') continue

                for(candidateRow in row until (mapSize.rows - 1)) {
                    for (candidateCol in (col+1) until mapSize.cols) {
                        val candidatePosition = Position2D(candidateRow, candidateCol)

                        if(map[candidatePosition] != '#') continue

                        val candidateDirection = position.directionTo(candidatePosition)
                        val downLeftDirection = candidateDirection.rotate90Clockwise()

                        (position + downLeftDirection)
                            .takeIf { it.isValid(mapSize) }
                            ?.takeIf { map[it] == '#' }
                            ?: run { continue }

                        (candidatePosition + downLeftDirection)
                            .takeIf { it.isValid(mapSize) }
                            ?.takeIf { map[it] == '#' }
                            ?: run { continue }

                        squaresCount++
                    }
                }
            }
        }

        return squaresCount
    }

    val testInputsPart1 = mapOf(
        1 to listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """.trimIndent(),
                """
                .#..#
                .....
                .....
                .#..#
                .....
            """.trimIndent(),
                """
                .....
                .....
                .##..
                .##..
                .....
            """.trimIndent(),
                """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """.trimIndent(),
        ),
        2 to listOf(
            """
                #..#
                .##.
                .##.
                #..#
            """.trimIndent(),
                """
                #...#
                .....
                ..#.#
                .....
                #.#.#
            """.trimIndent(),
                """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
            """.trimIndent(),
                """
                .##..
                .##.#
                .....
                #.##.
                ..##.
            """.trimIndent(),
        ),
        5 to listOf(
            """
                #.#.#
                .....
                #.#.#
                .....
                #.#.#
            """.trimIndent(),
        ),
        30 to listOf(
            """
                #####
                #####
                #####
                #####
                #####
            """.trimIndent(),
        ),
    )
    val testInputsPart2 = mapOf(
        1 to listOf(
            """
#...#
.....
.....
.....
#...#
            """.trimIndent(),
            """
.#...
....#
.....
#....
...#.
            """.trimIndent(),
            """
..#..
.....
#...#
.....
..#..
            """.trimIndent(),
            """
....#..
.......
#......
.......
......#
.......
..#....
            """.trimIndent(),
        ),
        6 to listOf(
            """
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
            """.trimIndent(),
            """
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
            """.trimIndent(),
        ),
        5 to listOf(
            """
#.###
.##.#
##.##
.#.#.
.##.#
            """.trimIndent(),
        ),
        196 to listOf(
            """
#######
#######
#######
#######
#######
#######
#######
            """.trimIndent(),
        ),
    )
    val input = readInput("Day03")

    testInputsPart1.entries
        .flatMap { (amount, inputs) ->
            inputs.map { input -> input to amount }
        }
        .forEachIndexed { index, (input, squaresAmount) ->
            println("Part 1 test ${index + 1}")
            printTimedResult(expectedValue = squaresAmount) {
                part1(input)
            }
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day03_part1_result").toInt()) {
        part1(input)
    }

    testInputsPart2.entries
        .flatMap { (amount, inputs) ->
            inputs.map { input -> input to amount }
        }
        .forEachIndexed { index, (input, squaresAmount) ->
            println("Part 2 test ${index + 1}")
            printTimedResult(expectedValue = squaresAmount) {
                part2(input)
            }
        }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day03_part2_result").toInt()) {
        part2(input)
    }
}