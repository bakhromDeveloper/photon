package app.bakhrom.photon.domain.model

enum class BeamEnd {
    /** The beam reached the bulb. */
    BULB,

    /** The beam left the board. */
    ESCAPE,

    /** The beam hit a blocked cell. */
    BLOCKED,

    /** The beam fell into a loop. */
    LOOP
}

data class BeamTrace(
    /** Cells the beam passed through, in order. */
    val cells: List<Int>,
    /** Pointers that ended up lit. */
    val litPointers: Set<Int>,
    val end: BeamEnd,
    /** Direction the beam leaves the last cell in. */
    val endDir: Direction,
    val bulbLit: Boolean,
    val solved: Boolean
)
