package gridUtils

open class Direction2D(
    val rowOffset: Int,
    val colOffset: Int,
) {
    operator fun component1(): Int = rowOffset
    operator fun component2(): Int = colOffset

    fun copy(
        rowOffset: Int = this.rowOffset,
        colOffset: Int = this.colOffset,
    ): Direction2D = Direction2D(
        rowOffset = rowOffset,
        colOffset = colOffset,
    )

    final override fun equals(other: Any?): Boolean =
        other is Direction2D && rowOffset == other.rowOffset && colOffset == other.colOffset

    final override fun hashCode(): Int =
        31 * rowOffset + colOffset

    override fun toString(): String =
        "Direction2D($rowOffset, $colOffset)"

    sealed class Adjacent(rowOffset: Int, colOffset: Int) : Direction2D(rowOffset, colOffset) {
        companion object : Iterable<Adjacent> {
            val Up get() = Orthogonal.Up
            val UpRight get() = Diagonal.UpRight
            val Right get() = Orthogonal.Right
            val DownRight get() = Diagonal.DownRight
            val Down get() = Orthogonal.Down
            val DownLeft get() = Diagonal.DownLeft
            val Left get() = Orthogonal.Left
            val UpLeft get() = Diagonal.UpLeft

            val entries: Set<Adjacent> by lazy {
                setOf(Up, UpRight, Right, DownRight, Down, DownLeft, Left, UpLeft)
            }

            override fun iterator(): Iterator<Adjacent> = entries.iterator()
        }
    }

    sealed class Orthogonal(rowOffset: Int, colOffset: Int) : Adjacent(rowOffset, colOffset) {
        object Up : Orthogonal(-1, 0) {
            override fun toString() = "Direction2D.Up"
        }
        object Right : Orthogonal(0, +1) {
            override fun toString() = "Direction2D.Right"
        }
        object Down : Orthogonal(+1, 0) {
            override fun toString() = "Direction2D.Down"
        }
        object Left : Orthogonal(0, -1) {
            override fun toString() = "Direction2D.Left"
        }

        fun flip(): Orthogonal {
            return when(this) {
                Up -> Down
                Right -> Left
                Down -> Up
                Left -> Right
            }
        }

        companion object : Iterable<Orthogonal> {
            val entries: Set<Orthogonal> by lazy { setOf(Up, Right, Down, Left) }
            override fun iterator(): Iterator<Orthogonal> = entries.iterator()
        }
    }

    sealed class Diagonal(rowOffset: Int, colOffset: Int) : Adjacent(rowOffset, colOffset) {
        object UpLeft : Diagonal(-1, -1) {
            override fun toString() = "Direction2D.UpLeft"
        }
        object UpRight : Diagonal(-1, +1) {
            override fun toString() = "Direction2D.UpRight"
        }
        object DownRight : Diagonal(+1, +1) {
            override fun toString() = "Direction2D.DownRight"
        }
        object DownLeft : Diagonal(+1, -1) {
            override fun toString() = "Direction2D.DownLeft"
        }

        companion object : Iterable<Diagonal> {
            val entries: Set<Diagonal> by lazy { setOf(UpLeft, UpRight, DownRight, DownLeft) }
            override fun iterator(): Iterator<Diagonal> = entries.iterator()
        }
    }

    companion object {
        val Up get() = Orthogonal.Up
        val UpRight get() = Diagonal.UpRight
        val Right get() = Orthogonal.Right
        val DownRight get() = Diagonal.DownRight
        val Down get() = Orthogonal.Down
        val DownLeft get() = Diagonal.DownLeft
        val Left get() = Orthogonal.Left
        val UpLeft get() = Diagonal.UpLeft
    }
}