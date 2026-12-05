package app.atrium.data.immich

import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MediaKind
import app.atrium.data.immich.api.model.AssetTypeEnum
import app.atrium.data.immich.api.model.AssetVisibility
import app.atrium.data.immich.api.model.BoolFilter
import app.atrium.data.immich.api.model.DateFilter
import app.atrium.data.immich.api.model.EnumFilterAssetType
import app.atrium.data.immich.api.model.EnumFilterAssetVisibility
import app.atrium.data.immich.api.model.IdsFilter
import app.atrium.data.immich.api.model.NumberFilterNullable
import app.atrium.data.immich.api.model.SearchFilter

internal fun AssetQuery.toSearchFilter(): SearchFilter = SearchFilter(
    albumIds = mergeIdsFilter(albumIds, excludedAlbumIds),
    personIds = mergeIdsFilter(personIds, excludedPersonIds),
    tagIds = mergeIdsFilter(tagIds, excludedTagIds),
    rating = minRating?.let { NumberFilterNullable(gte = it.toDouble()) },
    hasAlbums = hasAlbums?.let { BoolFilter(eq = it) },
    hasPeople = hasPeople?.let { BoolFilter(eq = it) },
    hasTags = hasTags?.let { BoolFilter(eq = it) },
    type = mediaKind?.let { kind ->
        EnumFilterAssetType(
            eq = when (kind) {
                MediaKind.IMAGE -> AssetTypeEnum.IMAGE
                MediaKind.VIDEO -> AssetTypeEnum.VIDEO
            },
        )
    },
    isFavorite = isFavorite?.let { BoolFilter(eq = it) },
    visibility = EnumFilterAssetVisibility(eq = AssetVisibility.TIMELINE),
    takenAt = if (takenAfter != null || takenBefore != null) {
        DateFilter(gte = takenAfter, lt = takenBefore)
    } else {
        null
    },
)

/** `any` = gewählte Quelle, `none` = ausgeschlossene Einträge; beide dürfen zugleich greifen. */
private fun mergeIdsFilter(any: List<String>?, none: Set<String>): IdsFilter? {
    val selected = any?.takeIf { it.isNotEmpty() }
    val excluded = none.takeIf { it.isNotEmpty() }?.toList()
    if (selected == null && excluded == null) return null
    return IdsFilter(any = selected, none = excluded)
}
