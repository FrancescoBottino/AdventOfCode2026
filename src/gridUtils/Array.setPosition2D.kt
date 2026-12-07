package gridUtils

operator fun <T> Array<Array<T>>.set(position: Position2D, value: T) {
    this[position.row][position.col] = value
}