fun main() {
    fun parseInput(input: String): Triple<String, Int, Int> {
        return input.lines().let {
            Triple(
                it[0].split(": ").last(),
                it[1].split(": ").last().toInt(),
                it[2].split(": ").last().toInt(),
            )
        }
    }

    fun part1_naive(input: String): String {
        val (seed, start, length) = parseInput(input)

        var mem = seed
        var step = 0

        while(mem.length < start + length) {
            mem += mem.substring(step, step + step + 1).reversed()
            step++
        }

        return mem.substring(start - 1, start + length - 1)
    }

    fun findStep(offset: Long): Long {
        var step = ((-1.0 + kotlin.math.sqrt(1.0 + 8.0 * offset)) / 2.0).toLong() + 1
        while (step * (step + 1) / 2 <= offset) step++
        while ((step - 1) * step / 2 > offset) step--

        return step
    }

    fun findBaseIndex(
        baseSize: Int,
        currentIndex: Long,
    ): Int {
        if(currentIndex < baseSize) return currentIndex.toInt()

        val step = findStep(currentIndex - baseSize)
        assert(step >= 1)

        val previousSize = baseSize + (step - 1) * step / 2
        val indexInAddedPortion = currentIndex - previousSize
        val invertedIndex = step - indexInAddedPortion - 1
        val previousIndex = (step - 1) + invertedIndex

        return findBaseIndex(baseSize, previousIndex)
    }

    fun solve(
        seed: String,
        start: Long,
        length: Int,
    ): String {
        val requiredIndices = (start - 1) until (start - 1 + length)

        return requiredIndices
            .map { finalIndex -> findBaseIndex(seed.length, finalIndex) }
            .map { baseIndex -> seed[baseIndex] }
            .joinToString(separator = "", prefix = "", postfix = "") { it.toString() }
    }

    fun part1(input: String): String {
        val (seed, start, length) = parseInput(input)
        return solve(seed, start.toLong(), length)
    }

    fun part2(input: String): String {
        val (seed, start, length) = parseInput(input)
        return solve(seed, start + 100000000000000, length)
    }

    val testInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent()
    val input = readInput("Day08")

    /*
    println("Part 1 naive test")
    printTimedResult(expectedValue = "dceacbed") {
        part1_naive(testInput)
    }

    println("Part 1 naive")
    printTimedResult(expectedValue = readInput("Day08_part1_result")) {
        part1_naive(input)
    }

     */

    println("Part 1 smart test")
    printTimedResult(expectedValue = "dceacbed") {
        part1(testInput)
    }

    println("Part 1 smart")
    printTimedResult(expectedValue = readInput("Day08_part1_result")) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = "edebcaac") {
        part2(testInput)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day08_part2_result")) {
        part2(input)
    }
}
