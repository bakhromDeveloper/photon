package app.bakhrom.photon.domain.model

enum class Language(val code: String, val displayName: String, val shortCode: String) {
    UZBEK("uz", "O'zbekcha", "UZ"),
    RUSSIAN("ru", "Русский", "RU"),
    ENGLISH("en", "English", "EN");

    companion object {
        fun fromCode(code: String?): Language = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
