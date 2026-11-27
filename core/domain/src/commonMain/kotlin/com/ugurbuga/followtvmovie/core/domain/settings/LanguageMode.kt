package com.ugurbuga.followtvmovie.core.domain.settings

enum class LanguageMode(val code: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    TURKISH("tr"),
    SPANISH("es"),
    GERMAN("de"),
    FRENCH("fr"),
    JAPANESE("ja");

    companion object {
        fun fromCode(code: String?): LanguageMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
        }
    }
}
