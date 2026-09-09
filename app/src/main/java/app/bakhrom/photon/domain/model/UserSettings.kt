package app.bakhrom.photon.domain.model

data class UserSettings(
    val language: Language = Language.ENGLISH,
    val languageChosen: Boolean = false,
    val difficulty: Difficulty = Difficulty.EASY,
    val themeId: ThemeId = ThemeId.MIDNIGHT,
    val accentId: AccentId = AccentId.MINT,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)
