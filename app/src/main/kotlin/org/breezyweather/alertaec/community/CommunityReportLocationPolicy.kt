package org.breezyweather.alertaec.community

import java.util.Locale
import kotlin.math.abs

/** Community queries share an approximate area only by explicit choice. */
internal object CommunityReportLocationPolicy {
    data class Zone(val latitude: Double, val longitude: Double)

    private fun valid(latitude: Double, longitude: Double): Boolean =
        latitude.isFinite() && longitude.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0

    fun zoneForQuery(
        consent: Boolean,
        latitude: Double?,
        longitude: Double?,
        timestamp: Long?,
        now: Long,
    ): Zone? {
        if (!consent || latitude == null || longitude == null || timestamp == null ||
            timestamp <= 0 || timestamp > now || now - timestamp > 600_000L || !valid(latitude, longitude)) return null
        return Zone(String.format(Locale.US, "%.2f", latitude).toDouble(),
            String.format(Locale.US, "%.2f", longitude).toDouble())
    }

    fun filters(latitude: Double?, longitude: Double?): String {
        if (latitude == null || longitude == null || !valid(latitude, longitude)) return ""
        return String.format(Locale.US, "&latitude=gte.%.2f&latitude=lte.%.2f&longitude=gte.%.2f&longitude=lte.%.2f",
            (latitude - 0.5).coerceAtLeast(-90.0), (latitude + 0.5).coerceAtMost(90.0),
            (longitude - 0.5).coerceAtLeast(-180.0), (longitude + 0.5).coerceAtMost(180.0))
    }

    // On-device filtering of the limited national sample does not send the selected location.
    fun isNearby(latitude: Double, longitude: Double, reportLatitude: Double?, reportLongitude: Double?): Boolean =
        reportLatitude != null && reportLongitude != null && valid(latitude, longitude) &&
            valid(reportLatitude, reportLongitude) &&
            abs(latitude - reportLatitude) <= 0.5 && abs(longitude - reportLongitude) <= 0.5
}
