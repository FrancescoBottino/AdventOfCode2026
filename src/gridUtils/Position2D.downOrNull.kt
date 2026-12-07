package gridUtils

fun Position2D.downOrNull(size: Size2D): Position2D? = down().takeIf { it.isValid(size) }