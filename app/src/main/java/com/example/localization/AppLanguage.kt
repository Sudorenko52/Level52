package com.example.localization

enum class AppLanguage(val code: String, val title: String, val flag: String) {
    EN("en", "English", "🇺🇸"),
    UK("uk", "Українська", "🇺🇦");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}
