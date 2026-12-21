package org.breezyweather.ui.map

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Colour scale advertised by GeoServer (WMS GetLegendGraphic JSON).
 * A legend is not evidence that a specific map tile was actually rendered.
 */
internal object InamhiLegend {
    data class Entry(val value: String, val color: Int)
    data class Legend(
        val title: String,
        val unit: String,
        val entries: List<Entry>,
        val official: Boolean = true,
    )

    private val cache = HashMap<String, Legend>()

    fun unit(layer: String): String = when (layer) {
        InamhiLayers.PRECIPITATION_3H, InamhiLayers.PRECIPITATION_24H -> "mm"
        InamhiLayers.TEMPERATURE_3H, InamhiLayers.TEMPERATURE_1H -> "°C"
        InamhiLayers.WIND_3H -> "km/h"
        InamhiLayers.HUMIDITY_1H -> "%"
        else -> ""
    }

    /** Se usa solo si GeoServer tarda o devuelve HTML/XML en vez de GetLegendGraphic JSON. */
    private fun fallback(layer: String): Legend = when (layer) {
        InamhiLayers.PRECIPITATION_3H, InamhiLayers.PRECIPITATION_24H -> Legend(
            InamhiLayers.title(layer), "mm",
            listOf(Entry("Llovizna", 0xFFB7E3FF.toInt()), Entry("Lluvia ligera", 0xFF55B9FF.toInt()),
                Entry("Lluvia moderada", 0xFF1976D2.toInt()), Entry("Lluvia fuerte", 0xFF7B1FA2.toInt()),
                Entry("Precipitación intensa", 0xFFE53935.toInt()))
        )
        InamhiLayers.TEMPERATURE_3H, InamhiLayers.TEMPERATURE_1H -> Legend(
            InamhiLayers.title(layer), "°C",
            listOf(Entry("Frío", 0xFF2166AC.toInt()), Entry("Templado", 0xFFFEE08B.toInt()),
                Entry("Cálido", 0xFFF46D43.toInt()), Entry("Muy cálido", 0xFFD73027.toInt()))
        )
        InamhiLayers.WIND_3H -> Legend(
            InamhiLayers.title(layer), "km/h",
            listOf(Entry("Calma", 0xFFB3E5FC.toInt()), Entry("Moderado", 0xFF29B6F6.toInt()),
                Entry("Fuerte", 0xFF1565C0.toInt()))
        )
        else -> Legend(InamhiLayers.title(layer), unit(layer), listOf(
            Entry("Baja", 0xFFB7E3FF.toInt()), Entry("Media", 0xFF42A5F5.toInt()), Entry("Alta", 0xFF1565C0.toInt())
        ))
    }

    suspend fun load(layer: String): Legend? = withContext(Dispatchers.IO) {
        synchronized(cache) { cache[layer] }?.let { return@withContext it }
        val url = InamhiLayers.WMS_URL + "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetLegendGraphic" +
            "&FORMAT=application/json&LAYER=" + URLEncoder.encode(layer, "UTF-8")
        var connection: HttpURLConnection? = null
        val legend = try {
            ensureActive()
            val request = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("User-Agent", "AlertaEC/0.1 (Android; leyenda INAMHI)")
            }
            connection = request
            if (request.responseCode !in 200..299 || !isJsonContentType(request.contentType)) {
                null
            } else {
                val body = request.inputStream.bufferedReader().use { input ->
                    val text = StringBuilder()
                    val buffer = CharArray(4096)
                    while (true) {
                        ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(text.length + count <= 256 * 1024) { "WMS legend too large" }
                        text.append(buffer, 0, count)
                    }
                    text.toString()
                }
                val first = JSONObject(body).getJSONArray("Legend").getJSONObject(0)
                val raster = first.getJSONArray("rules").getJSONObject(0)
                    .getJSONArray("symbolizers").getJSONObject(0).getJSONObject("Raster")
                val array = raster.getJSONObject("colormap").getJSONArray("entries")
                require(array.length() <= 256) { "WMS legend has too many entries" }
                val entries = (0 until array.length()).mapNotNull { i ->
                    val item = array.getJSONObject(i)
                    val color = runCatching {
                        android.graphics.Color.parseColor(item.optString("color").trim())
                    }.getOrNull()
                    val quantity = item.optString("quantity").trim()
                    val label = item.optString("label").trim()
                    val value = quantity.ifBlank { label }
                    color?.takeIf { value.isNotEmpty() }?.let { Entry(value, it) }
                }
                Legend(InamhiLayers.title(layer), unit(layer), entries)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
        ensureActive()
        val result = legend?.takeIf { it.entries.isNotEmpty() }
            ?: fallback(layer).copy(official = false)
        if (result.official) synchronized(cache) { cache[layer] = result }
        result
    }

    private fun isJsonContentType(contentType: String?): Boolean =
        contentType?.substringBefore(';')?.trim()?.equals("application/json", ignoreCase = true) == true
}
