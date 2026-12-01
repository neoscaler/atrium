package app.atrium.`data`.immich.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class UserPreferencesUpdateDto(
  public val albums: AlbumsUpdate? = null,
  public val avatar: AvatarUpdate? = null,
  public val cast: CastUpdate? = null,
  public val download: DownloadUpdate? = null,
  public val emailNotifications: EmailNotificationsUpdate? = null,
  public val folders: FoldersUpdate? = null,
  public val memories: MemoriesUpdate? = null,
  public val people: PeopleUpdate? = null,
  public val purchase: PurchaseUpdate? = null,
  public val ratings: RatingsUpdate? = null,
  public val recentlyAdded: RecentlyAddedUpdate? = null,
  public val sharedLinks: SharedLinksUpdate? = null,
  public val tags: TagsUpdate? = null,
)
