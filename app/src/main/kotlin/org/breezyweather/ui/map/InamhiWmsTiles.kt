package org.breezyweather.ui.map

import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.tan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal object InamhiWmsTiles {
    data class ProbeResult(
        val httpCode: Int,
        val contentType: String?,
        val byteCount: Int,
        val decoded: Boolean,
        val nonTransparentPixels: Int,
        val distinctOpaqueColors: Int = 0,
    ) {
        val hasMeteorologicalPixels: Boolean = isMeteorologicalRaster(
            decoded,
            nonTransparentPixels,
            distinctOpaqueColors,
        )
    }

    internal fun hasExpectedTileDimensions(width: Int, height: Int): Boolean =
        width == 256 && height == 256

    internal fun isMeteorologicalRaster(
        decoded: Boolean,
        nonTransparentPixels: Int,
        distinctOpaqueColors: Int,
    ): Boolean = decoded && nonTransparentPixels > 0 && distinctOpaqueColors >= 2

    fun url(layer: String, time: Instant): String {
        require(layer in InamhiLayers.all)
        val params = listOf(
            "SERVICE=WMS",
            "VERSION=1.1.1",
            "REQUEST=GetMap",
            "LAYERS=" + URLEncoder.encode(layer, "UTF-8"),
            "STYLES=",
            "SRS=EPSG:3857",
            "BBOX={bbox-epsg-3857}",
            "WIDTH=256",
            "HEIGHT=256",
            "FORMAT=image/png",
            "TRANSPARENT=TRUE",
            "TILED=TRUE",
            // Request XML errors rather than exception images that resemble weather tiles.
            "EXCEPTIONS=application%2Fvnd.ogc.se_xml",
            "TIME=" + URLEncoder.encode(time.toString(), "UTF-8")
        )
        return InamhiLayers.WMS_URL + "?" + params.joinToString("&")
    }

    /**
     * Makes one bounded GetMap request for the visible area. A 200 response is
     * not enough: WMS may return an exception image or a fully transparent PNG.
     */
    suspend fun probe(
        layer: String,
        time: Instant,
        latitude: Double,
        longitude: Double,
        zoom: Double = 8.0,
    ): ProbeResult? = withContext(Dispatchers.IO) {
        if (layer !in InamhiLayers.all || !InamhiLayers.covers(latitude, longitude)) return@withContext null
        val (x, y) = webMercator(latitude, longitude)
        val halfSpan = 20_037_508.34 / 2.0.pow(zoom.coerceIn(1.0, 18.0) - 1.0)
        val bbox = String.format(Locale.US, "%.2f,%.2f,%.2f,%.2f", x - halfSpan, y - halfSpan, x + halfSpan, y + halfSpan)
        val url = InamhiLayers.WMS_URL + "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
            "&LAYERS=" + URLEncoder.encode(layer, "UTF-8") +
            "&STYLES=&SRS=EPSG:3857&BBOX=$bbox&WIDTH=256&HEIGHT=256" +
            "&FORMAT=image/png&TRANSPARENT=TRUE&EXCEPTIONS=application%2Fvnd.ogc.se_xml" +
            "&TIME=" + URLEncoder.encode(time.toString(), "UTF-8")
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "AlertaEC/0.1 (Android; WMS probe)")
        }
        try {
            ensureActive()
            val code = connection.responseCode
            ensureActive()
            val contentType = connection.contentType
            if (code !in 200..299 || contentType?.startsWith("image/", ignoreCase = true) != true) {
                return@withContext ProbeResult(code, contentType, 0, false, 0)
            }
            val bytes = connection.inputStream.use { input -> readBounded(input) { ensureActive() } }
            ensureActive()
            // Inspect dimensions before full decode: a tiny compressed response must not
            // be allowed to request an unbounded bitmap allocation.
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (!hasExpectedTileDimensions(bounds.outWidth, bounds.outHeight)) {
                return@withContext ProbeResult(code, contentType, bytes.size, false, 0)
            }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return@withContext ProbeResult(code, contentType, bytes.size, false, 0)
            try {
                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                val visible = pixels.count { (it ushr 24) != 0 }
                val colors = pixels.asSequence()
                    .filter { (it ushr 24) != 0 }
                    .distinct()
                    .take(32)
                    .count()
                ProbeResult(code, contentType, bytes.size, true, visible, colors)
            } finally {
                bitmap.recycle()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun webMercator(latitude: Double, longitude: Double): Pair<Double, Double> {
        val safeLatitude = latitude.coerceIn(-85.05112878, 85.05112878)
        val x = longitude * 20_037_508.34 / 180.0
        val y = ln(tan((90.0 + safeLatitude) * PI / 360.0)) * 20_037_508.34 / PI
        return x to y
    }

    internal fun readBounded(input: java.io.InputStream, checkActive: () -> Unit): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            checkActive()
            val count = input.read(buffer)
            if (count < 0) return output.toByteArray()
            require(output.size() + count <= 2 * 1024 * 1024) { "WMS image too large" }
            output.write(buffer, 0, count)
        }
    }
}
