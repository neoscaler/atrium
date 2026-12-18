package app.atrium.domain

/**
 * Asset-IDs, die zuletzt gezeigt wurden. Der Feed startet damit nicht bei jeder
 * neuen Sitzung wieder bei den neuesten Fotos, sondern setzt hinter dem
 * Sichtfenster fort.
 */
interface ShowHistoryRepository {
    suspend fun recentAssets(): Set<String>
    suspend fun recordShown(assetIds: Collection<String>)
}

/** Fenster der zuletzt gezeigten Assets; entspricht ~42 h bei 30 s Intervall. */
const val SHOW_HISTORY_SIZE = 5000
