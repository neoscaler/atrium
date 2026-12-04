package app.atrium.feature.settings

import app.atrium.core.model.AppSettings

/** Genau eine Quellengruppe ist aktiv; die Einträge darin sind mehrfach wählbar. */
internal enum class SourceType {
    LIBRARY,
    FAVORITES,
    ALBUMS,
    PEOPLE,
    TAGS,
}

internal fun AppSettings.sourceType(): SourceType = when {
    favoritesOnly -> SourceType.FAVORITES
    albumIds.isNotEmpty() -> SourceType.ALBUMS
    personIds.isNotEmpty() -> SourceType.PEOPLE
    tagIds.isNotEmpty() -> SourceType.TAGS
    else -> SourceType.LIBRARY
}

/** Anzahl gewählter Einträge der Gruppe, null wenn leer. */
internal fun AppSettings.countFor(type: SourceType): Int? = when (type) {
    SourceType.ALBUMS -> albumIds.size
    SourceType.PEOPLE -> personIds.size
    SourceType.TAGS -> tagIds.size
    SourceType.LIBRARY, SourceType.FAVORITES -> 0
}.takeIf { it > 0 }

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
