import gridUtils.Position2D
import java.util.*

fun <T> bfsDistance(start: T, getNeighbors: (T) -> Set<T>): Map<T, Int> {
    val distances = mutableMapOf(start to 0)
    val queue: Queue<T> = ArrayDeque(listOf(start))

    while (queue.isNotEmpty()) {
        val current = queue.remove()
        val currentDistance = distances.getValue(current)

        for (neighbor in getNeighbors(current)) {
            if (neighbor !in distances) {
                distances[neighbor] = currentDistance + 1
                queue.add(neighbor)
            }
        }
    }

    return distances
}

fun bfsPaths(start: Position2D, getNeighbors: (Position2D) -> Set<Position2D>): Map<Position2D, List<Position2D>> {
    val predecessors = mutableMapOf<Position2D, Position2D>()
    val queue: Queue<Position2D> = ArrayDeque(listOf(start))
    val visited = mutableSetOf(start)

    while (queue.isNotEmpty()) {
        val current = queue.remove()

        for (neighbor in getNeighbors(current)) {
            if (visited.add(neighbor)) {
                predecessors[neighbor] = current
                queue.add(neighbor)
            }
        }
    }

    val paths = mutableMapOf<Position2D, List<Position2D>>()
    for (node in visited) {
        val path = LinkedList<Position2D>()
        var current: Position2D? = node

        while (current != null) {
            path.addFirst(current)
            current = predecessors[current]
        }

        paths[node] = path
    }

    return paths
}