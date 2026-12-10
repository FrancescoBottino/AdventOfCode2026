package gridUtils

operator fun <T> Grid2D<T>.get(position2D: Position2D): T? {
    return map[position2D]
}