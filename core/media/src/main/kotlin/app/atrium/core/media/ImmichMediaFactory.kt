package app.atrium.core.media

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import app.atrium.core.common.AppDispatchers
import app.atrium.core.datastore.SecureStore
import app.atrium.core.model.ServerConfig
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Path.Companion.toOkioPath

private const val DISK_CACHE_BYTES = 512L * 1024 * 1024

/**
 * Baut Coil-ImageLoader und Media3-HttpDataSource mit x-api-key-Header
 * (only for the configured Immich host). Rebuild on config change.
 * Caches deliberately small for 24/7 operation.
 */
@Singleton
class ImmichMediaFactory @Inject constructor(
    @ApplicationContext private val context: Context,
    secureStore: SecureStore,
    dispatchers: AppDispatchers,
) {
    @Volatile
    var imageLoader: ImageLoader

    @Volatile
    var httpDataSourceFactory: DefaultHttpDataSource.Factory

    init {
        CoroutineScope(dispatchers.io + SupervisorJob()).launch {
            secureStore.config.collectLatest { config ->
                if (config != null) rebuild(config) else Unit
            }
        }
        // synchroner Initial-Build MIT Auth, damit der Player sofort starten kann
        val auth = secureStore.read()?.let { authFor(it) }
        imageLoader = buildImageLoader(auth)
        httpDataSourceFactory = buildDataSourceFactory(auth)
    }

    @UnstableApi
    private fun rebuild(config: ServerConfig) {
        val auth = authFor(config)
        imageLoader = buildImageLoader(auth)
        httpDataSourceFactory = buildDataSourceFactory(auth)
    }

    private fun buildImageLoader(auth: Pair<String, String>?): ImageLoader {
        val okHttp = OkHttpClient.Builder()
            .addInterceptor { chain -> chain.proceed(chain.request().withApiKey(auth)) }
            .build()
        return ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(okHttp)) }
            .memoryCache {
                // A decoded 2560x1440 frame is ~15 MB, so 10 % of the heap (~19 MB
                // here) can hold barely one slide: the preloaded neighbor was evicted
                // and the slide showed black while it decoded. 25 % holds current +
                // both neighbors and is still bounded for 24/7 use.
                coil3.memory.MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache { buildDiskCache(context.cacheDir.toOkioPath().resolve("image_cache")) }
            .build()
    }

    private fun buildDataSourceFactory(auth: Pair<String, String>?): DefaultHttpDataSource.Factory {
        val factory = DefaultHttpDataSource.Factory()
            .setUserAgent("Atrium/0.1.0 (Android)")
        if (auth != null) {
            factory.setDefaultRequestProperties(mapOf("x-api-key" to auth.second))
        }
        return factory
    }
}

/** Disk-Cache mit festem Directory — ohne directory wirft Coil bei jedem Load "directory == null". */
internal fun buildDiskCache(directory: okio.Path): coil3.disk.DiskCache =
    coil3.disk.DiskCache.Builder()
        .directory(directory)
        .maxSizeBytes(DISK_CACHE_BYTES)
        .build()

/** Host + API-Key aus der ServerConfig; null wenn kein Host parsebar. */
internal fun authFor(config: ServerConfig): Pair<String, String>? {
    val host = runCatching { URI(config.baseUrl).host }.getOrNull() ?: return null
    return host to config.apiKey
}

/** x-api-key nur an den konfigurierten Immich-Host, nie an andere. */
internal fun Request.withApiKey(auth: Pair<String, String>?): Request =
    if (auth != null && url.host == auth.first) {
        newBuilder().header("x-api-key", auth.second).build()
    } else {
        this
    }
