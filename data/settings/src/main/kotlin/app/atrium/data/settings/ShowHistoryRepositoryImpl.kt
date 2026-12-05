package app.atrium.data.settings

import android.content.Context
import app.atrium.domain.SHOW_HISTORY_SIZE
import app.atrium.domain.ShowHistoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class ShowHistoryRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : ShowHistoryRepository {

    private val prefs = context.getSharedPreferences("atrium_show_history", Context.MODE_PRIVATE)
    private val mutex = Mutex()

    override suspend fun recentAssets(): Set<String> = withContext(Dispatchers.IO) {
        decode(prefs.getString(KEY_ASSET_IDS, null))
    }

    override suspend fun recordShown(assetIds: Collection<String>) = withContext(Dispatchers.IO) {
        if (assetIds.isEmpty()) return@withContext
        mutex.withLock {
            val ids = LinkedHashSet(decode(prefs.getString(KEY_ASSET_IDS, null)))
            assetIds.forEach { id ->
                ids.remove(id)
                ids.add(id)
            }
            val trimmed = ids.toList().takeLast(SHOW_HISTORY_SIZE)
            prefs.edit().putString(KEY_ASSET_IDS, trimmed.joinToString(SEPARATOR)).apply()
        }
    }

    private fun decode(raw: String?): Set<String> = raw
        ?.split(SEPARATOR)
        ?.filterTo(LinkedHashSet()) { it.isNotEmpty() }
        ?: emptySet()

    private companion object {
        const val KEY_ASSET_IDS = "asset_ids"
        const val SEPARATOR = "\n"
    }
}
