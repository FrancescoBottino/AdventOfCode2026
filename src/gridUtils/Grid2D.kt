package gridUtils

data class Grid2D<T>(
    val size: Size2D,
    val map: Map<Position2D, T>
)
