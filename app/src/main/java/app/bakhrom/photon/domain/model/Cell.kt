package app.bakhrom.photon.domain.model

enum class PieceType {
    /** Empty cell - the beam passes straight through. */
    EMPTY,

    /** Laser pointer - bends the beam towards the direction it faces. */
    POINTER,

    /** Blocked cell - swallows the beam. */
    BLOCK
}

data class Cell(
    val type: PieceType,
    val dir: Direction = Direction.UP
)
