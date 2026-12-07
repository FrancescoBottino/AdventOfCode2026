package gridUtils

fun Position2D.upOrNull(size: Size2D): Position2D? = up().takeIf { it.isValid(size) }