package com.example.domain.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat

/**
 * Optional, foreground-only Android GPS tracker using LocationManager.
 * - Requires explicit runtime permission before requesting updates.
 * - Holds positions strictly in memory; never persists or shares location history.
 */
class GpsLocationTracker(private val context: Context) {

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private var listener: LocationListener? = null

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun startTracking(
        onUpdate: (Location) -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        val lm = locationManager ?: run {
            onError("Location service unavailable on this device.")
            return false
        }
        if (!hasLocationPermission()) {
            onError("Location permission required to display your position.")
            return false
        }

        stopTracking()

        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            onError("Device GPS / Location services are turned off.")
            return false
        }

        val activeListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onUpdate(location)
            }

            override fun onProviderDisabled(provider: String) {
                if (!runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) &&
                    !runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
                ) {
                    onError("Location provider disabled.")
                }
            }
        }
        listener = activeListener

        return try {
            // Deliver last known fix immediately for responsive UX if available
            val lastGps = if (gpsEnabled) {
                lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            } else null
            val lastNet = if (netEnabled) {
                lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } else null
            val bestLast = listOfNotNull(lastGps, lastNet).minByOrNull { it.accuracy }
            if (bestLast != null) onUpdate(bestLast)

            if (gpsEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2500L,
                    3f,
                    activeListener,
                    Looper.getMainLooper()
                )
            }
            if (netEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    3500L,
                    5f,
                    activeListener,
                    Looper.getMainLooper()
                )
            }
            true
        } catch (se: SecurityException) {
            listener = null
            onError("Location permission denied.")
            false
        } catch (e: Exception) {
            listener = null
            onError(e.localizedMessage ?: "Failed to start GPS tracking.")
            false
        }
    }

    fun stopTracking() {
        val active = listener ?: return
        listener = null
        try {
            locationManager?.removeUpdates(active)
        } catch (_: Exception) {
            // Safe cleanup
        }
    }
}
