package gridUtils

operator fun <T> Grid2D<T>.set(position2D: Position2D, value: T): Grid2D<T> {
    return copy(map = map + (position2D to value))
}