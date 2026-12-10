import gridUtils.*

fun main() {
    fun findMinTotal(
        robots: List<Position2D>,
        distances: Map<Position2D, Map<Position2D, Int>>,
        robotIndex: Int = 0,
        takenShelters: Set<Position2D> = emptySet(),
        memo: MutableMap<Set<Position2D>, Int> = mutableMapOf()
    ): Int {
        if (robotIndex == robots.size) return 0

        if (takenShelters in memo) return memo[takenShelters]!!

        val currentRobot = robots[robotIndex]
        val best = distances[currentRobot]
            ?.entries
            ?.filter { (shelter, _) -> shelter !in takenShelters }
            ?.fold(HUGE_NUMBER) { best, (shelter, distance) ->
                val total = distance + findMinTotal(robots, distances, robotIndex + 1, takenShelters + shelter, memo)
                minOf(best, total)
            }
            ?: throw RuntimeException()

        memo[takenShelters] = best
        return best
    }

    fun Grid2D<Char>.minInstructions(): Int {
        val robots = map.filter { it.value == '@' }.keys.toList()

        val robotsWithPaths = robots
            .associateWith { position ->
                bfsPaths(position) { currentPosition ->
                    currentPosition
                        .orthogonalNeighbors(size)
                        .filter { map[it] != '#' }
                        .toSet()
                }
            }
            .mapValues { (_, reachable) -> reachable.filter { map[it.value.last()] == 'S' } }
            .mapValues { (_, reachableShelters) -> reachableShelters.mapValues { (_, pathToShelter) -> pathToShelter.size - 1} }

        return findMinTotal(robots, robotsWithPaths)
    }

    fun part1(input: String): Long {
        val regions = input
            .trimIndent()
            .split("\n\n")
            .map { region ->
                region.trimIndent()
                    .lines()
                    .map { line ->
                        line
                            .toList()
                            .toTypedArray()
                    }
                    .toTypedArray()
                    .asGrid2D()
            }

        val total = regions
            .map { it.minInstructions() }
            .fold(1L) { p, c -> p * c }

        return total
    }

    fun part2(input: String): Long {
        return 0L
    }

    //val input = readInput("Day10")

    val testInput = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################
        
        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################
        
        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent()
    val input = readInput("Day10")

    println("Part 1 test")
    printTimedResult(expectedValue = 48384) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day10_part1_result").toLong()) {
        part1(input)
    }
}
private const val HUGE_NUMBER = 1_500_000_000