package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class UserPreferencesResponseDto(
  public val albums: AlbumsResponse,
  public val cast: CastResponse,
  public val download: DownloadResponse,
  public val emailNotifications: EmailNotificationsResponse,
  public val folders: FoldersResponse,
  public val memories: MemoriesResponse,
  public val people: PeopleResponse,
  public val purchase: PurchaseResponse,
  public val ratings: RatingsResponse,
  public val recentlyAdded: RecentlyAddedResponse,
  public val sharedLinks: SharedLinksResponse,
  public val tags: TagsResponse,
)
