package app.atrium.core.datastore

import android.content.Context
import app.atrium.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Spiegel der Theme-Wahl in einer synchron lesbaren Preference. DataStore liefert erst
 * nach einem Suspend-Roundtrip, das Activity-Fenster zeichnet aber schon vorher — ohne
 * diesen Hinweis zeigt der erste Frame das System-Theme statt der gewählten Variante.
 *
 * Einziger Leser ist der Activity-Start; alles andere liest [SettingsStore].
 */
@Singleton
class AppearanceHint @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("atrium_appearance", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = prefs.getString(KEY_THEME_MODE, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        set(value) {
            prefs.edit().putString(KEY_THEME_MODE, value.name).apply()
        }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
