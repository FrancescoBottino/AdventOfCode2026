package gridUtils

fun Position2D.rightOrNull(size: Size2D): Position2D? = right().takeIf { it.isValid(size) }