package app.atrium.domain

import app.atrium.core.model.Album
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.Person

interface ImmichRepository {
    suspend fun albums(): List<Album>

    suspend fun people(): List<Person>

    suspend fun searchAssets(query: AssetQuery = AssetQuery()): AssetPage

    /** Gesichts-Boxen eines Assets (normalisiert 0..1), für Smart Cropping. */
    suspend fun facesFor(assetId: String): List<FaceBox>

    /** Memories vom Typ "on this day" als MediaAssets inkl. Badge-Text. */
    suspend fun memoriesOnThisDay(): List<MediaAsset>
}
