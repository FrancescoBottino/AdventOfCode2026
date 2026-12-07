package gridUtils

fun Position2D.orthogonalNeighbors(size: Size2D? = null): Set<Position2D> {
    return Direction2D.Orthogonal
        .map { this + it }
        .let { positions ->
            if(size != null) {
                positions.filter { it.isValid(size) }
            } else {
                positions
            }
        }
        .toSet()
}