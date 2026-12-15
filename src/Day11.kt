fun main() {
    fun part1(input: String): Long {
        return input
            .lines()
            .fold(2026L) { acc, line ->
                line
                    .removePrefix("acc = ")
                    .split(" if acc ", limit = 2)
                    .apply { assert(size in 1..2) }
                    .let {
                        val instruction: String = it[0]
                        val conditional: String? = it.getOrNull(1)

                        val canDoInstruction = conditional?.let {
                            val num = it.drop(2).trim().toLong()
                            if(it.startsWith("<")) {
                                acc < num
                            } else {
                                acc > num
                            }
                        } ?: true

                        if(!canDoInstruction) {
                            return@let acc
                        }

                        val (leftOperand, operation, rightOperand) = instruction
                            .split(" ")
                            .apply { assert(size == 3) }

                        when {
                            leftOperand == "acc" && operation == "+" -> {
                                acc + rightOperand.toLong()
                            }
                            rightOperand == "acc" && operation == "-" -> {
                                leftOperand.toLong() - acc
                            }
                            else -> throw RuntimeException("Invalid instruction: $line")
                        }
                    }
            }
    }

    fun part2(input: String): Long {
        return 0L
    }

    //val input = readInput("Day10")

    val testInput = """
        acc = acc + 48 if acc < 460
        acc = 1538 - acc
        acc = 2109 - acc if acc > 1055
        acc = acc + 513
        acc = acc + -8 if acc > 1554
        acc = 3937 - acc
        acc = 4773 - acc if acc > 2385
        acc = acc + 1 if acc > 2380
        acc = 4765 - acc if acc < 2382
        acc = acc + -1 if acc < 2384
        acc = 4769 - acc if acc < 2385
        acc = acc + -359
    """.trimIndent()
    val input = readInput("Day11")

    println("Part 1 test")
    printTimedResult(expectedValue = 3545) {
        part1(testInput)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day11_part1_result").toLong()) {
        part1(input)
    }
}