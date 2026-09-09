package app.bakhrom.photon.domain.model

enum class PieceType {
    /** Bo'sh katak - nur to'g'ri o'tib ketadi. */
    EMPTY,

    /** Lazer ko'rsatkichi - nurni o'zi qaragan tomonga buradi. */
    POINTER,

    /** To'siq - nurni yutadi. */
    BLOCK
}

data class Cell(
    val type: PieceType,
    val dir: Direction = Direction.UP
)
