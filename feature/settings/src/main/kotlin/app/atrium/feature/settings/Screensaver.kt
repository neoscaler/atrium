package app.atrium.feature.settings

import android.content.Context
import android.provider.Settings

internal enum class ScreensaverState {
    /** Ausgewählt und eingeschaltet. */
    ACTIVE,

    /** Ausgewählt, aber der Bildschirmschoner ist in Android aus. */
    DISABLED,

    /** Eine andere App (oder keine) ist ausgewählt. */
    NOT_SELECTED,
}

internal fun screensaverState(
    enabled: Boolean,
    components: String?,
    packageName: String,
): ScreensaverState {
    // Einträge sind ComponentName.flattenToString(), also "paket/klasse", durch ":" getrennt.
    val selected = components.orEmpty()
        .split(':')
        .any { entry -> entry.substringBefore('/', missingDelimiterValue = "") == packageName }
    return when {
        !selected -> ScreensaverState.NOT_SELECTED
        enabled -> ScreensaverState.ACTIVE
        else -> ScreensaverState.DISABLED
    }
}

internal fun readScreensaverState(context: Context): ScreensaverState = screensaverState(
    enabled = Settings.Secure.getInt(context.contentResolver, SCREENSAVER_ENABLED, 0) != 0,
    components = Settings.Secure.getString(context.contentResolver, SCREENSAVER_COMPONENTS),
    packageName = context.packageName,
)

/** Beide Keys sind in Android @hide und haben keine öffentliche Konstante. */
private const val SCREENSAVER_ENABLED = "screensaver_enabled"
private const val SCREENSAVER_COMPONENTS = "screensaver_components"
