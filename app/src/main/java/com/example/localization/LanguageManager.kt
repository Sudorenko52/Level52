package com.example.localization

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

object LanguageManager {
    private const val PREFS_NAME = "levelup_language_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    private val _currentLanguage = MutableStateFlow(AppLanguage.EN)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs.getString(KEY_LANGUAGE, null)
        val lang = if (savedCode != null) AppLanguage.fromCode(savedCode) else AppLanguage.EN
        _currentLanguage.value = lang
        applyLocale(lang)
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        _currentLanguage.value = language
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        applyLocale(language)
    }

    private fun applyLocale(language: AppLanguage) {
        val locale = if (language == AppLanguage.UK) Locale("uk", "UA") else Locale.ENGLISH
        Locale.setDefault(locale)
    }
}
