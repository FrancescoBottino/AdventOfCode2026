fun main() {
    fun String.matchesPeriod(period: Int): Boolean {
        val pattern = CharArray(period) { '?' }

        for (i in indices) {
            val color = this[i]
            if (color == '?') continue

            val slot = i % period
            when (pattern[slot]) {
                '?' -> pattern[slot] = color
                color -> Unit
                else -> return false
            }
        }

        return true
    }

    fun String.shortestInstructionLength(): Int {
        return (1..length).first { period -> matchesPeriod(period) }
    }

    fun part1(input: String): Long {
        return input
            .lines()
            .asSequence()
            .map { barcode -> barcode.shortestInstructionLength() }
            .map { it.toLong() }
            .sum()
    }

    fun part2(input: String): Long {
        return input
            .replace("\n", "")
            .shortestInstructionLength()
            .toLong()
    }

    val testInputPart1 = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent()
    val testInputPart2 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent()
    val input = readInput("Day04")

    println("Part 1 test")
    printTimedResult(expectedValue = 16) {
        part1(testInputPart1)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day04_part1_result").toLong()) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = 16) {
        part2(testInputPart2)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day04_part2_result").toLong()) {
        part2(input)
    }
}