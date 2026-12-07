package gridUtils

inline fun <reified T> Size2D.newGridOf(init: (Position2D) -> T): Array<Array<T>> {
    return Array(rows) { row ->
        Array(cols) { col ->
            val position = Position2D(row, col)
            init(position)
        }
    }
}