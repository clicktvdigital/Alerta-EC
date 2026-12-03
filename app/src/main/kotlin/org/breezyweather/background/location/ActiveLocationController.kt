package org.breezyweather.background.location

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

data class ActiveLocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double?,
    val accuracy: Float?,
    val timestamp: Long,
    val verticalAccuracyMeters: Float? = null,
)

object ActiveLocationController {

    private const val PREFS_NAME = "alerta_ec_active_location"
    private const val KEY_LATITUDE = "latitude"
    private const val KEY_LONGITUDE = "longitude"
    private const val KEY_ALTITUDE = "altitude"
    private const val KEY_ACCURACY = "accuracy"
    private const val KEY_VERTICAL_ACCURACY = "vertical_accuracy"
    private const val KEY_TIMESTAMP = "timestamp"

    fun start(context: Context) {
        val intent = Intent(context, ActiveLocationService::class.java).apply {
            action = ActiveLocationService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, ActiveLocationService::class.java))
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun bestHardwareLastKnown(context: Context): ActiveLocationSnapshot? {
        val fine = androidx.core.app.ActivityCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = androidx.core.app.ActivityCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager ?: return null
        val providers = buildList {
            if (fine) add(android.location.LocationManager.GPS_PROVIDER)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                add(android.location.LocationManager.FUSED_PROVIDER)
            }
            add(android.location.LocationManager.NETWORK_PROVIDER)
        }
        val best = providers.mapNotNull { p ->
            runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        }.maxByOrNull { loc ->
            val accPenalty = if (loc.hasAccuracy() && loc.accuracy > 0f) loc.accuracy.toLong() * 100L else 50_000L
            loc.time - accPenalty
        } ?: return null
        if (!best.latitude.isFinite() || !best.longitude.isFinite()) return null
        return ActiveLocationSnapshot(
            latitude = best.latitude,
            longitude = best.longitude,
            altitude = if (best.hasAltitude() && best.altitude.isFinite()) best.altitude else null,
            accuracy = if (best.hasAccuracy() && best.accuracy.isFinite() && best.accuracy >= 0f) best.accuracy else null,
            timestamp = best.time.takeIf { it > 0L } ?: System.currentTimeMillis(),
            verticalAccuracyMeters = if (
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                best.hasVerticalAccuracy() &&
                best.verticalAccuracyMeters.isFinite() &&
                best.verticalAccuracyMeters >= 0f
            ) best.verticalAccuracyMeters else null,
        )
    }

    fun getLatest(context: Context): ActiveLocationSnapshot? {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val latitude = preferences.getString(KEY_LATITUDE, null)?.toDoubleOrNull()
        val longitude = preferences.getString(KEY_LONGITUDE, null)?.toDoubleOrNull()
        val timestamp = preferences.getLong(KEY_TIMESTAMP, 0L)
        if (latitude == null || longitude == null || timestamp <= 0L || timestamp > now + 10_000L) {
            return bestHardwareLastKnown(context)
        }
        if (!latitude.isFinite() || latitude !in -90.0..90.0) return bestHardwareLastKnown(context)
        if (!longitude.isFinite() || longitude !in -180.0..180.0) return bestHardwareLastKnown(context)

        val altitude = preferences.getString(KEY_ALTITUDE, null)
            ?.takeIf { it.isNotBlank() }
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
        val storedAccuracy = preferences.getFloat(KEY_ACCURACY, -1f)
        val accuracy = storedAccuracy.takeIf { it.isFinite() && it >= 0f }
        val verticalAcc = preferences.getFloat(KEY_VERTICAL_ACCURACY, -1f)
            .takeIf { it.isFinite() && it >= 0f }

        val stored = ActiveLocationSnapshot(
            latitude = latitude,
            longitude = longitude,
            altitude = altitude,
            accuracy = accuracy,
            timestamp = timestamp,
            verticalAccuracyMeters = verticalAcc,
        )
        val hw = bestHardwareLastKnown(context)
        return if (hw != null && (hw.timestamp > stored.timestamp + 5_000L || (stored.accuracy == null && hw.accuracy != null))) {
            hw
        } else {
            stored
        }
    }
}
