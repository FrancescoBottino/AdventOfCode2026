import gridUtils.*

fun main() {
    fun parseBoard(input: String): Grid2D<MazeCell> {
        val lines = input.lines()
        val size = Size2D(lines.size, lines.first().length)
        val map = lines.flatMapIndexed { row, line ->
            line.mapIndexed { col, char ->
                Position2D(row, col) to (MazeCell.map[char] ?: error("Unknown char $char"))
            }
        }.toMap()

        return Grid2D(size, map)
    }

    fun Map<Position2D, MazeCell>.emptyNeighborsOf(position: Position2D): List<Position2D> =
        Direction2D.Orthogonal
            .map { position + it }
            .filter { get(it) == MazeCell.Empty }

    fun Map<Position2D, MazeCell>.possibleMovesAt(position: Position2D): Set<MazeCell> {
        val connectionTypes = Direction2D.Orthogonal.associateWith { dir ->
            (get(position + dir) ?: MazeCell.Wall).connectionTypesToNeighbors[dir.flip()]!!
        }

        val required = connectionTypes
            .filterValues { it == MazeCell.ConnectionType.MustConnect }
            .keys
            .fold(MazeCell.traces) { acc, dir ->
                acc.intersect(MazeCell.possibleCellsConnectionInDirection[dir.flip()]!!)
            }

        val blocked = connectionTypes
            .filterValues { it == MazeCell.ConnectionType.CannotConnect }
            .keys
            .fold(emptySet<MazeCell>()) { acc, dir ->
                acc.union(MazeCell.possibleCellsConnectionInDirection[dir.flip()]!!)
            }

        return required - blocked
    }

    data class PropagationResult(
        val grid: Grid2D<MazeCell>,
        val moves: Map<Position2D, Set<MazeCell>>,
        val newlyPlaced: List<Position2D>
    )

    fun Grid2D<MazeCell>.applyAllForcedMoves(
        initialMoves: Map<Position2D, Set<MazeCell>> = emptyMap(),
        changedPosition: Position2D? = null
    ): PropagationResult? {
        val mutableMap = map.toMutableMap()
        val mutableMoves = initialMoves.toMutableMap().apply { changedPosition?.let(::remove) }
        val newlyPlaced = mutableListOf<Position2D>().apply { changedPosition?.let(::add) }

        val initialQueue = if (changedPosition == null) {
            size.filter { mutableMap[it] == MazeCell.Empty }
        } else {
            mutableMap.emptyNeighborsOf(changedPosition)
        }

        val queue = ArrayDeque(initialQueue)
        val inQueue = initialQueue.toMutableSet()

        fun enqueueEmptyNeighbors(pos: Position2D) {
            mutableMap.emptyNeighborsOf(pos)
                .filter(inQueue::add)
                .forEach(queue::addLast)
        }

        tailrec fun propagate(): Boolean {
            val pos = queue.removeFirstOrNull() ?: return true
            inQueue.remove(pos)

            if (mutableMap[pos] != MazeCell.Empty) return propagate()

            val candidates = mutableMap.possibleMovesAt(pos)
            when (candidates.size) {
                0 -> return false
                1 -> {
                    mutableMap[pos] = candidates.single()
                    newlyPlaced.add(pos)
                    mutableMoves.remove(pos)
                    enqueueEmptyNeighbors(pos)
                }
                else -> mutableMoves[pos] = candidates
            }
            return propagate()
        }

        return if (propagate()) {
            PropagationResult(copy(map = mutableMap), mutableMoves, newlyPlaced)
        } else {
            null
        }
    }

    fun Grid2D<MazeCell>.printCost(): Long = size.sumOf { position ->
        val basePrintCost = map[position]?.printCost ?: 0
        val positionFactor = 1L + position.row + (position.col * 1000)
        basePrintCost * positionFactor
    }

    fun part1(input: String): Long {
        return parseBoard(input)
            .applyAllForcedMoves()
            ?.grid
            ?.printCost()
            ?: error("Couldn't solve")
    }

    fun Grid2D<MazeCell>.hasNoPrematureLoop(
        newlyPlaced: List<Position2D>,
        totalNonWallCells: Int
    ): Boolean {
        val visited = mutableSetOf<Position2D>()

        tailrec fun isComponentValid(
            queue: ArrayDeque<Position2D>,
            size: Int = 0,
            touchesEmpty: Boolean = false
        ): Boolean {
            val pos = queue.removeFirstOrNull()
                ?: return touchesEmpty || size == totalNonWallCells

            val cell = map[pos]!!
            val nextPositions = cell.connectsTo.map { pos + it }
            val hitsEmpty = nextPositions.any { map[it] == MazeCell.Empty }

            nextPositions
                .filter { map[it] != MazeCell.Empty && visited.add(it) }
                .forEach(queue::addLast)

            return isComponentValid(queue, size + 1, touchesEmpty || hitsEmpty)
        }

        return newlyPlaced.all { startPos ->
            !visited.add(startPos) || isComponentValid(ArrayDeque(listOf(startPos)))
        }
    }

    fun Grid2D<MazeCell>.backtrackFill(
        totalNonWallCells: Int = map.values.count { it != MazeCell.Wall },
        initialMoves: Map<Position2D, Set<MazeCell>> = emptyMap(),
        changedPosition: Position2D? = null
    ): Grid2D<MazeCell>? {
        val (grid, moves, newlyPlaced) = applyAllForcedMoves(initialMoves, changedPosition) ?: return null

        if (!grid.hasNoPrematureLoop(newlyPlaced, totalNonWallCells)) return null
        if (moves.isEmpty()) return grid

        val (position, guesses) = moves.entries.minBy { it.value.size }
        return guesses.firstNotNullOfOrNull { cellValue ->
            grid.set(position, cellValue).backtrackFill(totalNonWallCells, moves, position)
        }
    }

    fun part2(input: String): Long =
        parseBoard(input).backtrackFill()?.printCost() ?: error("Couldn't solve")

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
    val connectsTo: Set<Direction2D.Orthogonal> get() = emptySet()
    val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType>

    sealed interface Trace: MazeCell {
        override val connectionTypesToNeighbors: Map<Direction2D.Orthogonal, ConnectionType>
            get() = Direction2D.Orthogonal.associateWith { dir ->
                if (dir in connectsTo) ConnectionType.MustConnect else ConnectionType.CannotConnect
            }
    }

    data object TopLeftCorner : Trace {
        override val char = '┌'
        override val printCost = 5L
        override val connectsTo = setOf(Direction2D.Right, Direction2D.Down)
    }

    data object TopRightCorner : Trace {
        override val char = '┐'
        override val printCost = 7L
        override val connectsTo = setOf(Direction2D.Left, Direction2D.Down)
    }

    data object BotLeftCorner : Trace {
        override val char = '└'
        override val printCost = 11L
        override val connectsTo = setOf(Direction2D.Up, Direction2D.Right)
    }

    data object BotRightCorner : Trace {
        override val char = '┘'
        override val printCost = 13L
        override val connectsTo = setOf(Direction2D.Up, Direction2D.Left)
    }

    data object Horizontal : Trace {
        override val char = '─'
        override val printCost = 3L
        override val connectsTo = setOf(Direction2D.Left, Direction2D.Right)
    }

    data object Vertical : Trace {
        override val char = '│'
        override val printCost = 2L
        override val connectsTo = setOf(Direction2D.Up, Direction2D.Down)
    }

    data object Empty : MazeCell {
        override val char = '.'
        override val connectionTypesToNeighbors by lazy {
            Direction2D.Orthogonal.associateWith { ConnectionType.Unconstrained }
        }
    }

    data object Wall : MazeCell {
        override val char = '#'
        override val connectionTypesToNeighbors by lazy {
            Direction2D.Orthogonal.associateWith { ConnectionType.CannotConnect }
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
            all.filterIsInstance<Trace>().toSet()
        }

        val map: Map<Char, MazeCell> by lazy {
            all.associateBy { it.char }
        }

        val possibleCellsConnectionInDirection by lazy {
            Direction2D.Orthogonal.associateWith { dir ->
                traces.filter { dir.flip() in it.connectsTo }.toSet()
            }
        }
    }

    sealed interface ConnectionType {
        data object MustConnect : ConnectionType
        data object CannotConnect : ConnectionType
        data object Unconstrained : ConnectionType
    }
}