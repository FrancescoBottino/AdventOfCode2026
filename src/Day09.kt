import gridUtils.*

fun main() {
    fun parseBoard(input: String): Grid2D<MazeCell> {
        val lines = input.lines()

        val map = mutableMapOf<Position2D, MazeCell>()
        val size = Size2D(lines.size, lines.first().length)

        lines.forEachIndexed { row, line ->
            line.forEachIndexed { col, char ->
                map[Position2D(row, col)] = MazeCell.map[char] ?: throw IllegalStateException("Unknown char $char")
            }
        }

        return Grid2D(size, map.toMap())
    }

    fun Grid2D<MazeCell>.getPossibleMoves(): Map<Position2D, Set<MazeCell>> {
        return size
            .filter { position -> get(position) == MazeCell.Empty }
            .associateWith { position ->
                val neighboors = Direction2D.Orthogonal
                    .associateWith { direction -> get(position + direction) ?: MazeCell.Wall }
                val connectionTypes = neighboors
                    .entries
                    .associate { (direction, cell) -> direction to cell.connectionTypesToNeighbors[direction.flip()]!! }

                val required = connectionTypes
                    .filter { it.value == MazeCell.ConnectionType.MustConnect }
                    .keys
                    .fold(MazeCell.traces) { set, direction ->
                        set.intersect(MazeCell.possibleCellsConnectionInDirection[direction.flip()]!!)
                    }

                val blocked = connectionTypes
                    .filter { it.value == MazeCell.ConnectionType.CannotConnect }
                    .keys
                    .fold(emptySet<MazeCell>()) { set, direction ->
                        set.union(MazeCell.possibleCellsConnectionInDirection[direction.flip()]!!)
                    }

                required - blocked
            }
    }

    fun Grid2D<MazeCell>.applyAllForcedMoves(): Grid2D<MazeCell> {
        var current = this
        do {
            val moves = current.getPossibleMoves()
            val safeMoves = moves
                .filter { it.value.size == 1 }
                .mapValues { (_, value) -> value.single() }

            val updatedMap = current.map + safeMoves

            current = current.copy(map = updatedMap)
        } while(safeMoves.isNotEmpty())

        return current
    }

    fun Grid2D<MazeCell>.printCost(): Long {
        return size
            .map { position ->
                val basePrintCost = map[position]?.printCost ?: 0
                val positionFactor = 1L + (position.row) + (position.col * 1000)

                basePrintCost * positionFactor
            }
            .sum()
    }

    fun part1(input: String): Long {
        return parseBoard(input)
            .applyAllForcedMoves()
            .printCost()
    }

    fun Grid2D<MazeCell>.isValid(): Boolean {
        val connectionsValid = map
            .filter { (_, cell) -> cell in MazeCell.traces }
            .all { (position, cell) ->
                Direction2D.Orthogonal
                    .filter { direction -> cell.connectionTypesToNeighbors[direction]!! == MazeCell.ConnectionType.MustConnect }
                    .all { direction -> (map[position + direction] ?: MazeCell.Wall).connectionTypesToNeighbors[direction.flip()] != MazeCell.ConnectionType.CannotConnect }
            }

        if (!connectionsValid) return false

        val totalNonWallCells = map.values.count { it != MazeCell.Wall }
        val visited = mutableSetOf<Position2D>()

        for ((startPos, startCell) in map) {
            if (startCell !in MazeCell.traces || startPos in visited) continue

            var componentSize = 0
            var touchesEmpty = false
            val queue = ArrayDeque<Position2D>()
            queue.add(startPos)
            visited.add(startPos)

            while (queue.isNotEmpty()) {
                val pos = queue.removeFirst()
                componentSize++
                val cell = map[pos]!!

                for (dir in Direction2D.Orthogonal) {
                    if (cell.connectionTypesToNeighbors[dir] != MazeCell.ConnectionType.MustConnect) continue
                    val nextPos = pos + dir
                    val nextCell = map[nextPos] ?: MazeCell.Wall

                    if (nextCell == MazeCell.Empty) {
                        touchesEmpty = true
                    } else if (visited.add(nextPos)) {
                        queue.add(nextPos)
                    }
                }
            }

            // Closed loop that doesn't cover the whole board -> invalid
            if (!touchesEmpty && componentSize < totalNonWallCells) {
                return false
            }
        }

        return true
    }

    fun Grid2D<MazeCell>.backtrackFill(): Grid2D<MazeCell>? {
        val grid = this.applyAllForcedMoves()

        if(!grid.isValid()) return null //check connections not met, loops, cut off segments

        if(grid.map.values.none { it is MazeCell.Empty })
            return grid

        val moves = grid.getPossibleMoves()
        if(moves.isEmpty()) {
            return null
        }

        assert(moves.values.none { it.size == 1 })

        val (position, guesses) = moves.entries.minBy { it.value.size }

        return guesses.firstNotNullOfOrNull { cellValue ->
            grid.set(position, cellValue).backtrackFill()
        }
    }

    fun part2(input: String): Long {
        return parseBoard(input)
            .backtrackFill()
            ?.printCost()
            ?: throw RuntimeException("Couldn't solve")
    }

    val input = readInput("Day09").asAscii8Maze()

    val testInput0 = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent().asAscii8Maze()
    println("Part 1 test 0")
    printTimedResult(expectedValue = 290521) {
        part1(testInput0)
    }

    val testInput1 = """
        F-7
        |#|
        L-J
    """.trimIndent().asAscii8Maze()
    println("Part 1 test 1")
    printTimedResult(expectedValue = 50104) {
        part1(testInput1)
    }

    val testInput2 = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent().asAscii8Maze()
    println("Part 1 test 2")
    printTimedResult(expectedValue = 1853455) {
        part1(testInput2)
    }

    println("Part 1")
    printTimedResult(expectedValue = readInput("Day09_part1_result").toLong()) {
        part1(input)
    }

    println("Part 2 test 0")
    printTimedResult(expectedValue = 662985) {
        part2(testInput0)
    }

    println("Part 2 test 2")
    printTimedResult(expectedValue = 2663193) {
        part2(testInput2)
    }

    println("Part 2")
    printTimedResult(expectedValue = readInput("Day09_part2_result").toLong()) {
        part2(input)
    }
}

private fun String.asAscii8Maze(): String {
    return this
        .replace("-", "─")
        .replace("|", "│")
        .replace("F", "┌")
        .replace("L", "└")
        .replace("J", "┘")
        .replace("7", "┐")
}

private sealed interface MazeCell {
    val char: Char
    val printCost: Long? get() = null
    val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType>

    data object TopLeftCorner: MazeCell {
        override val char: Char
            get() = '┌'
        override val printCost: Long
            get() = 5
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Right to ConnectionType.MustConnect,
                Direction2D.Down to ConnectionType.MustConnect,
                Direction2D.Up to ConnectionType.CannotConnect,
                Direction2D.Left to ConnectionType.CannotConnect,
            )
        }
    }

    data object TopRightCorner: MazeCell {
        override val char: Char
            get() = '┐'
        override val printCost: Long
            get() = 7
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Left to ConnectionType.MustConnect,
                Direction2D.Down to ConnectionType.MustConnect,
                Direction2D.Up to ConnectionType.CannotConnect,
                Direction2D.Right to ConnectionType.CannotConnect,
            )
        }
    }

    data object BotLeftCorner: MazeCell {
        override val char: Char
            get() = '└'
        override val printCost: Long
            get() = 11
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Up to ConnectionType.MustConnect,
                Direction2D.Right to ConnectionType.MustConnect,
                Direction2D.Left to ConnectionType.CannotConnect,
                Direction2D.Down to ConnectionType.CannotConnect,
            )
        }
    }

    data object BotRightCorner: MazeCell {
        override val char: Char
            get() = '┘'
        override val printCost: Long
            get() = 13
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Up to ConnectionType.MustConnect,
                Direction2D.Left to ConnectionType.MustConnect,
                Direction2D.Right to ConnectionType.CannotConnect,
                Direction2D.Down to ConnectionType.CannotConnect,
            )
        }
    }

    data object Horizontal: MazeCell {
        override val char: Char
            get() = '─'
        override val printCost: Long
            get() = 3
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Right to ConnectionType.MustConnect,
                Direction2D.Left to ConnectionType.MustConnect,
                Direction2D.Up to ConnectionType.CannotConnect,
                Direction2D.Down to ConnectionType.CannotConnect,
            )
        }
    }

    data object Vertical: MazeCell {
        override val char: Char
            get() = '│'
        override val printCost: Long
            get() = 2
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            mapOf(
                Direction2D.Up to ConnectionType.MustConnect,
                Direction2D.Down to ConnectionType.MustConnect,
                Direction2D.Left to ConnectionType.CannotConnect,
                Direction2D.Right to ConnectionType.CannotConnect,
            )
        }
    }

    data object Empty: MazeCell {
        override val char: Char
            get() = '.'
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            Direction2D.Orthogonal.entries.associateWith { ConnectionType.Unconstrained }
        }
    }

    data object Wall: MazeCell {
        override val char: Char
            get() = '#'
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType> by lazy {
            Direction2D.Orthogonal.entries.associateWith { ConnectionType.CannotConnect }
        }
    }

    companion object {
        val all: Set<MazeCell> by lazy {
            setOf(
                TopLeftCorner,
                TopRightCorner,
                BotLeftCorner,
                BotRightCorner,
                Vertical,
                Horizontal,
                Empty,
                Wall
            )
        }


        val traces: Set<MazeCell> by lazy {
            all - setOf(Empty, Wall)
        }

        val map: Map<Char, MazeCell> by lazy {
            all.associateBy { it.char }
        }

        val possibleCellsConnectionInDirection = mapOf(
            Direction2D.Up to setOf('│', '┌', '┐'),
            Direction2D.Right to setOf('─', '┘', '┐'),
            Direction2D.Down to setOf('│', '└', '┘'),
            Direction2D.Left to setOf('─', '└', '┌'),
        ).mapValues { (dir, chars) ->
            chars.map { map[it]!! }.toSet()
        }
    }

    sealed interface ConnectionType {
        data object MustConnect: ConnectionType
        data object CannotConnect: ConnectionType
        data object Unconstrained: ConnectionType
    }
}

private fun Grid2D<MazeCell>.asString(): String = buildString {
    size.rowIndexes.forEach { row ->
        size.colIndexes.forEach { col ->
            append(this@asString[Position2D(row, col)]!!.char)
        }
        append("\n")
    }
}