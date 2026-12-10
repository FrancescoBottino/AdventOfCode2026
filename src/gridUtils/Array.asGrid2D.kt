package gridUtils

fun <T> Array<Array<T>>.asGrid2D(): Grid2D<T> {
    val size = size2D
    val map = mutableMapOf<Position2D, T>()

    size.forEach { position2D ->
        map += position2D to get(position2D)
    }

    return Grid2D(size, map)
}