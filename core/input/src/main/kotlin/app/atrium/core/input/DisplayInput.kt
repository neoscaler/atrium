package app.atrium.core.input

/**
 * Eingabe-Abstraktion für den Player. App-Modus liefert Touch-Gesten,
 * ein späteres TV-Target liefert D-Pad-/Fernbedienungs-Events.
 */
sealed interface DisplayInput {
    data object Next : DisplayInput
    data object Previous : DisplayInput
    data object Tap : DisplayInput
    data object Center : DisplayInput
    data object Back : DisplayInput
}

fun interface DisplayInputHandler {
    fun onInput(input: DisplayInput)
}
