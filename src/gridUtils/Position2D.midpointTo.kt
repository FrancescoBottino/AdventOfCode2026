package gridUtils

fun Position2D.midpointTo(other: Position2D): Position2D {
    return Position2D((this.row + other.row) / 2, (this.col + other.col) / 2)
}