package com.fruvi.garden.core.common

import android.content.Context
import androidx.core.content.edit
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

/**
 * In-app language choice. Stored in plain SharedPreferences because it must be read
 * synchronously in Activity.attachBaseContext, before any coroutine can run.
 */
object LocaleHelper {
    const val SYSTEM = "system"
    const val ENGLISH = "en"
    const val VIETNAMESE = "vi"
    private const val PREFS = "fruvi_locale"
    private const val KEY = "language"

    fun saved(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, SYSTEM) ?: SYSTEM

    fun save(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putString(KEY, language) }
    }

    fun wrap(base: Context): Context {
        val language = saved(base)
        if (language == SYSTEM) return base
        val locale = Locale.forLanguageTag(language)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }
}
