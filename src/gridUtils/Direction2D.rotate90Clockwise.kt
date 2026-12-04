package gridUtils

fun Direction2D.rotate90Clockwise(): Direction2D {
    return Direction2D(
        rowOffset = this.colOffset,
        colOffset = -this.rowOffset,
    )
}