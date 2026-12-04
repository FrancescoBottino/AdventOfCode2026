package gridUtils

operator fun <T> Array<Array<T>>.get(position: Position2D): T {
    return this[position.row][position.col]
}