package gridUtils

fun Position2D.directionTo(other: Position2D): Direction2D {
    return Direction2D(
        other.row - this.row,
        other.col - this.col,
    )
}