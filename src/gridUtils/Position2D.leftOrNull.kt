package gridUtils

fun Position2D.leftOrNull(size: Size2D): Position2D? = left().takeIf { it.isValid(size) }