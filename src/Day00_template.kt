fun main() {
    fun part1(input: String): Long {
        return 0L
    }

    fun part2(input: String): Long {
        return 0L
    }

    val testInput = readInput("Day00_test")
    val input = readInput("Day00")

    println("Part 1 test")
    printTimedResult(expectedValue = null) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = null) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = null) {
        part2(testInput)
    }

    println("Part 2")
    printTimedResult(expectedValue = null) {
        part2(input)
    }
}
