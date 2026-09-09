package app.bakhrom.photon.domain.model

enum class BeamEnd {
    /** Nur lampochkaga yetib bordi. */
    BULB,

    /** Nur maydondan chiqib ketdi. */
    ESCAPE,

    /** Nur to'siqqa urildi. */
    BLOCKED,

    /** Nur halqaga tushib qoldi. */
    LOOP
}

data class BeamTrace(
    /** Nur kesib o'tgan kataklar, tartib bilan. */
    val cells: List<Int>,
    /** Yoritilgan ko'rsatkichlar. */
    val litPointers: Set<Int>,
    val end: BeamEnd,
    /** Oxirgi katakdan chiqish yo'nalishi. */
    val endDir: Direction,
    val bulbLit: Boolean,
    val solved: Boolean
)
