package gridUtils

data class Size2D(val rows: Int, val cols: Int): Iterable<Position2D> {
    override fun iterator(): Iterator<Position2D> = iterator {
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                yield(Position2D(row, col))
            }
        }
    }
}