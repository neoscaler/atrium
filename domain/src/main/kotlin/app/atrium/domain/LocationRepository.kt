package app.atrium.domain

fun interface LocationRepository {

    /** Aktueller Gerätestandort als (latitude, longitude). Failure wenn keine Permission oder kein Fix. */
    suspend fun currentLocation(): Result<Pair<Double, Double>>
}
