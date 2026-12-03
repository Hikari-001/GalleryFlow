package com.galleryflow.ui.settings

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Applies the user's language choice to the Android framework locale.
 * Call from Activity.attachBaseContext() for initial setup,
 * and recreate the Activity for runtime changes.
 */
object LocaleHelper {

    fun wrapContext(context: Context, languageCode: String): Context {
        val locale = localeFor(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun localeFor(languageCode: String): Locale = when (languageCode) {
        "zh" -> Locale.SIMPLIFIED_CHINESE
        "ja" -> Locale.JAPANESE
        "en" -> Locale.ENGLISH
        else -> Locale.ENGLISH
    }
}
