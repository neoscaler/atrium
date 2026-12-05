package app.atrium.domain

import app.atrium.core.model.Album
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag

interface ImmichRepository {
    suspend fun albums(): List<Album>

    suspend fun people(): List<Person>

    suspend fun tags(): List<Tag>

    suspend fun searchAssets(query: AssetQuery = AssetQuery()): AssetPage

    /** Zufallsauswahl aus der ganzen Bibliothek, gleiche Filter wie [searchAssets]. */
    suspend fun randomAssets(query: AssetQuery = AssetQuery()): List<MediaAsset>

    /** Face boxes of an asset (normalized 0..1), for smart cropping. */
    suspend fun facesFor(assetId: String): List<FaceBox>

    /** Memories der gewählten Typen als MediaAssets inkl. Badge-Text. */
    suspend fun memories(types: Set<MemoryKind>): List<MediaAsset>

    /**
     * Optional library numbers. Throws [app.atrium.core.model.AppError.Unauthorized]
     * when the API key lacks `asset.statistics`.
     */
    suspend fun statistics(filter: MediaFilter): LibraryStats
}
