package app.bakhrom.photon.presentation.navigation

/** The screens inside the app. Driven by a plain back stack, no library. */
sealed interface Destination {
    data object Menu : Destination
    data object Levels : Destination
    data object Records : Destination
    data object Settings : Destination
    data object About : Destination

    /** [token] opens the form in a clean state on every entry. */
    data class Feedback(val token: Int) : Destination {
        val sessionKey: String get() = "feedback_$token"
    }

    /** [token] separates each new game session. */
    data class Game(val level: Int, val token: Int) : Destination {
        val sessionKey: String get() = "game_${level}_$token"
    }
}
