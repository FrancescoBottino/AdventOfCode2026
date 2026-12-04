package gridUtils

fun Position2D.isValid(size: Size2D): Boolean {
    return row in 0 until size.rows && col in 0 until size.cols
}