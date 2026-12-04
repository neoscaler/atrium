package app.atrium.feature.settings

import app.atrium.core.model.AppSettings

/** Eine Quellengruppe gleichzeitig; innerhalb der Gruppe sind mehrere Einträge erlaubt. */
internal fun AppSettings.toggleAlbum(id: String, selected: Boolean): AppSettings =
    if (selected) {
        copy(albumIds = albumIds + id, personIds = emptySet(), tagIds = emptySet(), favoritesOnly = false)
    } else {
        copy(albumIds = albumIds - id)
    }

internal fun AppSettings.togglePerson(id: String, selected: Boolean): AppSettings =
    if (selected) {
        copy(albumIds = emptySet(), personIds = personIds + id, tagIds = emptySet(), favoritesOnly = false)
    } else {
        copy(personIds = personIds - id)
    }

internal fun AppSettings.toggleTag(id: String, selected: Boolean): AppSettings =
    if (selected) {
        copy(albumIds = emptySet(), personIds = emptySet(), tagIds = tagIds + id, favoritesOnly = false)
    } else {
        copy(tagIds = tagIds - id)
    }

internal fun AppSettings.selectFavorites(selected: Boolean): AppSettings =
    copy(
        albumIds = if (selected) emptySet() else albumIds,
        personIds = if (selected) emptySet() else personIds,
        tagIds = if (selected) emptySet() else tagIds,
        favoritesOnly = selected,
    )

internal fun AppSettings.selectWholeLibrary(): AppSettings =
    copy(albumIds = emptySet(), personIds = emptySet(), tagIds = emptySet(), favoritesOnly = false)

/** Wahr, wenn keine Quelle gewählt ist. */
internal val AppSettings.hasNoSource: Boolean
    get() = albumIds.isEmpty() && personIds.isEmpty() && tagIds.isEmpty() && !favoritesOnly
