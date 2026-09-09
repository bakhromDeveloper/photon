package app.bakhrom.photon.presentation.navigation

/** Ilova ichidagi ekranlar. Kutubxonasiz, oddiy back-stack bilan boshqariladi. */
sealed interface Destination {
    data object Menu : Destination
    data object Levels : Destination
    data object Records : Destination
    data object Settings : Destination
    data object About : Destination

    /** [token] ekranga har kirganda formani toza holatda ochadi. */
    data class Feedback(val token: Int) : Destination {
        val sessionKey: String get() = "feedback_$token"
    }

    /** [token] har safar yangi o'yin sessiyasini ajratadi. */
    data class Game(val level: Int, val token: Int) : Destination {
        val sessionKey: String get() = "game_${level}_$token"
    }
}
