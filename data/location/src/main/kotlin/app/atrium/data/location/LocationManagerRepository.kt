package app.atrium.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import app.atrium.domain.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Gerätestandort via LocationManager (kein Play-Services-Dependency).
 * Frischer Fix mit Timeout, Fallback auf lastKnownLocation.
 */
@Singleton
class LocationManagerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocationRepository {

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    override suspend fun currentLocation(): Result<Pair<Double, Double>> =
        withContext(Dispatchers.IO) {
            val lm = locationManager
                ?: return@withContext Result.failure(IllegalStateException("no location service"))
            if (!hasPermission()) {
                return@withContext Result.failure(SecurityException("location permission not granted"))
            }
            val provider = bestProvider(lm)
                ?: return@withContext Result.failure(IllegalStateException("no enabled location provider"))
            val fresh = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                requestCurrent(lm, provider)
            } else {
                requestCurrentLegacy(lm, provider)
            }
            val location = fresh ?: lm.getLastKnownLocation(provider)
            if (location != null) {
                Result.success(location.latitude to location.longitude)
            } else {
                Result.failure(IllegalStateException("no location available"))
            }
        }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    private fun bestProvider(lm: LocationManager): String? = when {
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> lm.getProviders(true).firstOrNull()
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrent(lm: LocationManager, provider: String): Location? =
        withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                lm.getCurrentLocation(provider, signal, ContextCompat.getMainExecutor(context)) { loc ->
                    if (cont.isActive) cont.resume(loc) { }
                }
            }
        }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun requestCurrentLegacy(lm: LocationManager, provider: String): Location? =
        withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        lm.removeUpdates(this)
                        if (cont.isActive) cont.resume(loc) { }
                    }
                }
                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                cont.invokeOnCancellation { lm.removeUpdates(listener) }
            }
        }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 10_000L
    }
}
