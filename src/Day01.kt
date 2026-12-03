fun main() {
    fun part1(input: String): Long {
        val ids = input
            .lines()
            .map { it.toLong() }

        val counts = mutableMapOf<Long, Int>()

        ids.forEach { id ->
            counts[id] = (counts[id] ?: 0) + 1
        }

        val commonIds = mutableListOf<Long>()

        repeat(3) {
            val id = counts.maxBy { it.value }.key
            commonIds += id
            counts -= id
        }

        return commonIds.reduce { acc, curr -> acc * curr }
    }

    fun part2(input: String): Long {
        val ids = input
            .lines()
            .map { it.toLong() }

        val counts = mutableMapOf<Long, Int>()

        ids.forEach { id ->
            counts[id] = (counts[id] ?: 0) + 1
        }

        val commonIds = mutableListOf<Long>()

        repeat(3) {
            val id = counts.minBy { it.value }.key
            commonIds += id
            counts -= id
        }

        return commonIds.reduce { acc, curr -> acc * curr }
    }

    val testInput = """57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76"""
    val input = readInput("Day01")

    println("Part 1 test")
    printTimedResult(expectedValue = 186276) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day01_part1_result").toLong()) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = 193050) {
        part2(testInput)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day01_part2_result").toLong()) {
        part2(input)
    }
}
