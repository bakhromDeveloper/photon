package app.bakhrom.photon.domain.model

/**
 * Qiyinlik maydon o'lchamiga, to'siqlar soniga, burilishlar zichligiga va
 * bosqichga beriladigan vaqtga ta'sir qiladi.
 */
enum class Difficulty(
    val minSize: Int,
    val maxSize: Int,
    /** Har necha bosqichda bitta to'siq qo'shiladi. */
    val blockStep: Int,
    /** To'g'ri qismlarga qo'shimcha ko'rsatkich qo'yish ehtimoli. */
    val straightChance: Double,
    /** Vaqt = timeBaseSec + par * timePerParSec. */
    val timeBaseSec: Int,
    val timePerParSec: Float
) {
    EASY(4, 5, blockStep = 8, straightChance = 0.20, timeBaseSec = 120, timePerParSec = 8f),
    MEDIUM(5, 6, blockStep = 5, straightChance = 0.32, timeBaseSec = 75, timePerParSec = 5f),
    HARD(6, 7, blockStep = 3, straightChance = 0.42, timeBaseSec = 45, timePerParSec = 3f);

    fun sizeFor(level: Int): Int = (minSize + (level - 1) / 20).coerceIn(minSize, maxSize)

    fun timeLimitMillis(par: Int): Long = ((timeBaseSec + par * timePerParSec) * 1000f).toLong()
}
