package com.example.data

import android.content.Context
import android.content.res.Configuration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "network_mode_prefs",
)

class LanguagePreferences(private val context: Context) {

  companion object {
    private val KEY_LANGUAGE = stringPreferencesKey("app_language")
    const val LANG_AR = "ar"
    const val LANG_EN = "en"
  }

  val languageFlow: Flow<String> = context.languageDataStore.data.map { prefs ->
    prefs[KEY_LANGUAGE] ?: defaultDeviceLanguage()
  }

  suspend fun setLanguage(langCode: String) {
    context.languageDataStore.edit { prefs ->
      prefs[KEY_LANGUAGE] = if (langCode == LANG_AR) LANG_AR else LANG_EN
    }
  }

  private fun defaultDeviceLanguage(): String =
    if (Locale.getDefault().language.equals(LANG_AR, ignoreCase = true)) LANG_AR else LANG_EN
}

/** Creates a localized Context matching [langCode] so resources update immediately on toggle. */
fun Context.localizedContext(langCode: String): Context {
  val locale = Locale(langCode)
  val config = Configuration(resources.configuration)
  config.setLocale(locale)
  config.setLayoutDirection(locale)
  return createConfigurationContext(config)
}
