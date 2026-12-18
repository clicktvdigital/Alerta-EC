package org.breezyweather.ui.map

import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class NoaaSatelliteFrame(
    val observedAt: Instant,
    val imageUrl: String,
    val crop: NoaaCrop? = null,
) {
    val key: String
        get() = if (crop == null) imageUrl else "$imageUrl#$crop"
}

/**
 * V5: listar los JPEG fechados publicados por NOAA, en vez de asumir el formato
 * de enlaces de sector_band.php. No presentar imágenes caducadas como recientes.
 * La región nsa cubre el norte de Sudamérica; no equivale a una imagen geolocal
 * de una vivienda ni a una alerta operacional.
 */
internal object NoaaSatelliteFrames {
    private const val NOAA_CDN = "https://cdn.star.nesdis.noaa.gov/GOES19/"

    // Ecuador occupies a compact, western window of the northern South America sector.
    val ECUADOR = NoaaCrop(left = 0.03f, top = 0.38f, right = 0.25f, bottom = 0.62f)

    private suspend fun fetch(
        directory: String,
        suffix: String,
        limit: Int = 24,
        crop: NoaaCrop? = ECUADOR,
    ): List<NoaaSatelliteFrame> = withContext(Dispatchers.IO) {
        val base = NOAA_CDN + directory.trim('/') + "/"
        val connection = URL(base).openConnection() as HttpURLConnection
        connection.connectTimeout = 5000
        connection.readTimeout = 10000
        connection.setRequestProperty("User-Agent", "AlertaEC/0.1 (GOES NOAA satellite viewer)")
        try {
            val now = Instant.now()
            parseListing(connection.inputStream.bufferedReader().use { it.readText() }, base, suffix, limit * 4, crop)
                .filter {
                    val age = java.time.Duration.between(it.observedAt, now)
                    !age.isNegative && age.toMinutes() < 360
                }
                .takeLast(limit)
        } finally {
            connection.disconnect()
        }
    }

    /** Parses the NOAA directory listing without scanning every HTML token with a global regex. */
    internal fun parseListing(
        html: String,
        base: String,
        suffix: String,
        limit: Int,
        crop: NoaaCrop? = null,
    ): List<NoaaSatelliteFrame> {
        val stamps = LinkedHashSet<String>()
        var offset = 0
        while (true) {
            val suffixStart = html.indexOf(suffix, offset)
            if (suffixStart < 0) break
            val stampStart = suffixStart - 11
            if (stampStart >= 0) {
                val stamp = html.substring(stampStart, suffixStart)
                if (stamp.all(Char::isDigit)) stamps += stamp
            }
            offset = suffixStart + suffix.length
        }
        return stamps.mapNotNull { stamp ->
            runCatching {
                val day = LocalDate.ofYearDay(stamp.substring(0, 4).toInt(), stamp.substring(4, 7).toInt())
                val observedAt = day.atTime(
                    stamp.substring(7, 9).toInt(),
                    stamp.substring(9, 11).toInt()
                ).toInstant(ZoneOffset.UTC)
                NoaaSatelliteFrame(observedAt, base + stamp + suffix, crop)
            }.getOrNull()
        }.sortedBy { it.observedAt }.takeLast(limit)
    }

    /**
     * Use the lightweight regional product on every device. The map is for rapid situational awareness,
     * not pixel-level inspection; 900x540 substantially reduces first-frame transfer on mobile data.
     */
    private fun size(compact: Boolean) = "900x540"
    private fun frames(compact: Boolean) = if (compact) 6 else 8

    suspend fun recent(compact: Boolean = false): List<NoaaSatelliteFrame> = fetch(
        "ABI/SECTOR/nsa/GEOCOLOR",
        "_GOES19-ABI-nsa-GEOCOLOR-${size(compact)}.jpg",
        frames(compact)
    )

    /** Rain: the "Sandwich" product highlights deep convective (storm) clouds, where heavy rain falls. */
    suspend fun rainRecent(compact: Boolean = false): List<NoaaSatelliteFrame> = fetch(
        "ABI/SECTOR/nsa/Sandwich",
        "_GOES19-ABI-nsa-Sandwich-${size(compact)}.jpg",
        frames(compact)
    )

    suspend fun lightningRecent(compact: Boolean = false): List<NoaaSatelliteFrame> = fetch(
        "GLM/SECTOR/nsa/EXTENT3",
        "_GOES19-GLM-nsa-EXTENT3-${size(compact)}.jpg",
        frames(compact)
    )

    suspend fun fullDiskRecent(compact: Boolean = false): List<NoaaSatelliteFrame> = fetch(
        "ABI/FD/GEOCOLOR",
        "_GOES19-ABI-FD-GEOCOLOR-${if (compact) "678x678" else "1808x1808"}.jpg",
        frames(compact),
        crop = null
    )
}
