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

    /**
     * A fix older than this is not a live position. It is dropped instead of being shown or sent as "current",
     * so an old cached point never stands in for a real GNSS reading.
     */
    private const val MAX_FIX_AGE_MS = 30L * 60L * 1000L

    fun start(context: Context) {
        val intent = Intent(context, ActiveLocationService::class.java).apply {
            action = ActiveLocationService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, ActiveLocationService::class.java))
    }

    private fun isFresh(timestamp: Long, now: Long): Boolean =
        timestamp > 0L && timestamp <= now + 10_000L && now - timestamp <= MAX_FIX_AGE_MS

    private fun isValidCoordinate(latitude: Double, longitude: Double): Boolean =
        latitude.isFinite() && latitude in -90.0..90.0 && longitude.isFinite() && longitude in -180.0..180.0

    /**
     * Best recent hardware fix. GPS/FUSED (real GNSS) wins whenever one is fresh; NETWORK (Wi-Fi/cell, much
     * coarser) is used only when no fresh GNSS fix exists.
     */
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
        val now = System.currentTimeMillis()
        val fresh = providers.mapNotNull { p ->
            runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        }.filter { loc ->
            isFresh(loc.time, now) && isValidCoordinate(loc.latitude, loc.longitude)
        }
        fun score(loc: android.location.Location): Long {
            val accPenalty = if (loc.hasAccuracy() && loc.accuracy > 0f) loc.accuracy.toLong() * 100L else 50_000L
            return loc.time - accPenalty
        }
        val isGnss: (android.location.Location) -> Boolean = { loc ->
            loc.provider != android.location.LocationManager.NETWORK_PROVIDER
        }
        val best = fresh.filter(isGnss).maxByOrNull(::score)
            ?: fresh.maxByOrNull(::score)
            ?: return null
        return ActiveLocationSnapshot(
            latitude = best.latitude,
            longitude = best.longitude,
            altitude = if (best.hasAltitude() && best.altitude.isFinite()) best.altitude else null,
            accuracy = if (best.hasAccuracy() && best.accuracy.isFinite() && best.accuracy >= 0f) best.accuracy else null,
            timestamp = best.time,
            verticalAccuracyMeters = if (
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                best.hasVerticalAccuracy() &&
                best.verticalAccuracyMeters.isFinite() &&
                best.verticalAccuracyMeters >= 0f
            ) best.verticalAccuracyMeters else null,
        )
    }

    /**
     * Latest real position: the stored GNSS fix or a fresher hardware fix. Anything older than [MAX_FIX_AGE_MS]
     * is ignored, and nothing static is ever substituted, so null means "no live fix yet".
     */
    fun getLatest(context: Context): ActiveLocationSnapshot? {
        val now = System.currentTimeMillis()
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val latitude = preferences.getString(KEY_LATITUDE, null)?.toDoubleOrNull()
        val longitude = preferences.getString(KEY_LONGITUDE, null)?.toDoubleOrNull()
        val timestamp = preferences.getLong(KEY_TIMESTAMP, 0L)
        val storedUsable = latitude != null && longitude != null &&
            isValidCoordinate(latitude, longitude) && isFresh(timestamp, now)
        val hardware = bestHardwareLastKnown(context)
        if (!storedUsable) return hardware

        val altitude = preferences.getString(KEY_ALTITUDE, null)
            ?.takeIf { it.isNotBlank() }
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() }
        val storedAccuracy = preferences.getFloat(KEY_ACCURACY, -1f)
        val accuracy = storedAccuracy.takeIf { it.isFinite() && it >= 0f }
        val verticalAcc = preferences.getFloat(KEY_VERTICAL_ACCURACY, -1f)
            .takeIf { it.isFinite() && it >= 0f }

        val stored = ActiveLocationSnapshot(
            latitude = latitude!!,
            longitude = longitude!!,
            altitude = altitude,
            accuracy = accuracy,
            timestamp = timestamp,
            verticalAccuracyMeters = verticalAcc,
        )
        return if (hardware != null && (hardware.timestamp > stored.timestamp + 5_000L || (stored.accuracy == null && hardware.accuracy != null))) {
            hardware
        } else {
            stored
        }
    }
}
