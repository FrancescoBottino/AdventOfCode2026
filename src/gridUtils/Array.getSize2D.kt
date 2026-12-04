package gridUtils

/**
 * asserts not empty and all rows same size
 */
val <T> Array<Array<T>>.size2D: Size2D
    get() {
        return Size2D(size, first().size)
    }