fun main() {
    fun parseInput(input: String): Set<Button> {
        return input
            .split(" ")
            .map { it.removePrefix("[") }
            .map { it.removeSuffix("]") }
            .map {
                when {
                    it == "oct" -> Button.Okt
                    it == "bksp" -> Button.Bksp
                    it.startsWith("*") -> Button.Mul(it.removePrefix("*").toInt())
                    it.startsWith("/") -> Button.Div(it.removePrefix("/").toInt())
                    it.contains("->") -> it.split("->").let { (from, to) -> Button.Swap(from, to) }
                    else -> Button.Digit(it.toInt())
                }
            }
            .toSet()
    }

    fun findReachable(
        buttons: Set<Button>,
        maxSteps: Int? = null,
        maxValue: Int? = null,
    ): Set<Int> {
        val visited = mutableSetOf(0)
        val queue = ArrayDeque<Pair<Int, Int>>().apply { add(0 to 0) }

        while (queue.isNotEmpty()) {
            val (current, steps) = queue.removeFirst()
            if (maxSteps != null && steps == maxSteps) continue

            for (button in buttons) {
                val next = button.applyTo(current)
                if (maxValue != null && next > maxValue) continue

                if (visited.add(next)) {
                    queue.add(next to steps + 1)
                }
            }
        }

        return visited
    }

    fun part1(input: String): Long = findReachable(parseInput(input), maxSteps = 3).sumOf { it.toLong() }

    fun part2(input: String): Long = findReachable(parseInput(input), maxValue = 9999).sumOf { it.toLong() }

    val testInput = """[9] [*9] [/2] [1->9] [oct] [bksp]""".trimIndent()
    val input = readInput("Day05")

    println("Part 1 test")
    printTimedResult(expectedValue = 4268) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day05_part1_result").toLong()) {
        part1(input)
    }

    println("Part 2 test")
    printTimedResult(expectedValue = 35332647) {
        part2(testInput)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day05_part2_result").toLong()) {
        part2(input)
    }
}

private sealed interface Button {
    fun applyTo(number: Int): Int

    data class Digit(val digit: Int): Button {
        override fun applyTo(number: Int): Int {
            return number * 10 + digit
        }
    }
    data class Mul(val digit: Int): Button {
        override fun applyTo(number: Int): Int {
            return number * digit
        }
    }
    data class Div(val digit: Int): Button {
        override fun applyTo(number: Int): Int {
            if(number == 0) return 0
            return number / digit
        }
    }
    data class Swap(val fromDigit: String, val toDigit: String): Button {
        override fun applyTo(number: Int): Int {
            return number.toString().replace(fromDigit, toDigit).toInt()
        }
    }
    data object Okt: Button {
        override fun applyTo(number: Int): Int {
            return number.toString(8).toInt()
        }
    }
    data object Bksp: Button {
        override fun applyTo(number: Int): Int {
            return number / 10
        }
    }
}
