package com.biasense.app.locale

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppLocale {
    fun applyFromPreferences(@Suppress("UNUSED_PARAMETER") context: Context, languageCode: String) {
        runCatching {
            when (languageCode) {
                "system" -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                "en" -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
                "ru" -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ru"))
                "ja" -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ja"))
                else -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            }
        }
    }
}
