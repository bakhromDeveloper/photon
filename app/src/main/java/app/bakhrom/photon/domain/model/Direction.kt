package app.bakhrom.photon.domain.model

/** The four directions the beam can travel in. */
enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    val opposite: Direction
        get() = when (this) {
            UP -> DOWN
            RIGHT -> LEFT
            DOWN -> UP
            LEFT -> RIGHT
        }

    fun rotatedCw(): Direction = entries[(ordinal + 1) % entries.size]

    /** How many clockwise turns it takes to get from [this] to [target]. */
    fun turnsTo(target: Direction): Int = (target.ordinal - ordinal + entries.size) % entries.size
}
