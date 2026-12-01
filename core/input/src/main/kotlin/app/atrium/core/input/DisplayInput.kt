package app.atrium.core.input

/**
 * Input abstraction for the player. App mode delivers touch gestures,
 * a later TV target delivers D-Pad/remote events.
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
