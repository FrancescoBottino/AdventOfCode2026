fun main() {
    val pattern: List<Char> = "roygbv".toList()

    fun findDistanceToNext(current: Char, next: Char): Int {
        val currentIndex = pattern.indexOf(current)
        val nextIndex = pattern.indexOf(next)

        return when {
            currentIndex < nextIndex -> nextIndex - currentIndex
            else -> pattern.size - (currentIndex - nextIndex)
        }
    }

    fun part1(input: String): Long {
        val steps: List<Char> = input.toList()

        var currentColor = 'r'
        var totDistance = 0L

        steps.forEach { step ->
            totDistance += findDistanceToNext(currentColor, step)
            currentColor = step
        }

        return totDistance
    }

    fun part2(input: String): Long {
        val steps: List<Char> = input.toList()

        val remainingSteps = steps
            .groupBy { step -> step }
            .mapValues { it.value.size }
            .toMutableMap()
        var currentColor = 'r'
        var totDistance = 0L

        while(remainingSteps.isNotEmpty()) {
            val (color, distance) = remainingSteps
                .keys
                .associateWith { step -> findDistanceToNext(currentColor, step) }
                .maxBy { it.value }

            val amountOfSteps = remainingSteps[color]!!

            assert(amountOfSteps >= 1)

            totDistance += (distance + ((amountOfSteps-1)*6))
            currentColor = color
            remainingSteps -= color
        }

        return totDistance
    }

    val testInput1 = """obbvb"""
    val testInput2 = """roygbv"""
    val testInput3 = """vbgyor"""
    val testInput4 = """vvvvvv"""
    val testInput5 = """rybryb"""
    val testInput6 = """vrvbvg"""
    val testInput7 = """groovyyoyo"""
    val testInput8 = """roygbvroygbvroygbv"""
    val input = readInput("Day02")

    println("Part 1 test 1")
    printTimedResult(expectedValue = 16) {
        part1(testInput1)
    }

    println("Part 1 test 2")
    printTimedResult(expectedValue = 11) {
        part1(testInput2)
    }

    println("Part 1 test 3")
    printTimedResult(expectedValue = 30) {
        part1(testInput3)
    }

    println("Part 1 test 4")
    printTimedResult(expectedValue = 35) {
        part1(testInput4)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day02_part1_result").toLong()) {
        part1(input)
    }

    println("Part 2 test 1")
    printTimedResult(expectedValue = 32) {
        part2(testInput5)
    }

    println("Part 2 test 2")
    printTimedResult(expectedValue = 33) {
        part2(testInput6)
    }

    println("Part 2 test 3")
    printTimedResult(expectedValue = 55) {
        part2(testInput7)
    }

    println("Part 2 test 4")
    printTimedResult(expectedValue = 103) {
        part2(testInput8)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day02_part2_result").toLong()) {
        part2(input)
    }
}
