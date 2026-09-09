package app.bakhrom.photon.domain.model

/** Nur harakatlanadigan to'rtta yo'nalish. */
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

    /** Soat yo'nalishi bo'yicha [this] dan [target] gacha necha burilish kerak. */
    fun turnsTo(target: Direction): Int = (target.ordinal - ordinal + entries.size) % entries.size
}
