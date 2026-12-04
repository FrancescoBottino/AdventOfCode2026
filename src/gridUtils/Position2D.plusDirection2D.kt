package gridUtils

operator fun Position2D.plus(direction: Direction2D): Position2D {
    return Position2D(
        this.row + direction.rowOffset,
        this.col + direction.colOffset,
    )
}