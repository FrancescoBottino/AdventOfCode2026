package gridUtils

val Direction2D.Companion.Orthogonal: Set<Direction2D>
    get() = setOf(
        Direction2D.Up,
        Direction2D.Right,
        Direction2D.Down,
        Direction2D.Left,
    )