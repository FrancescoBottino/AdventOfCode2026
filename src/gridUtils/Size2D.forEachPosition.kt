package gridUtils

fun Size2D.forEachPosition(action: (Position2D) -> Unit) {
    for(row in 0 until rows) {
        for(col in 0 until cols) {
            action(Position2D(row, col))
        }
    }
}