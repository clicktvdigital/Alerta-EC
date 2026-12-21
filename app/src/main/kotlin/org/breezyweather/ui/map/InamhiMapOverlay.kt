package org.breezyweather.ui.map

import java.time.Instant
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.rasterOpacity
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

/**
 * Límite de estilo: permite comprobar el ciclo de vida sin construir objetos
 * nativos de MapLibre durante las pruebas JVM.
 */
internal interface InamhiOverlayStyle {
    fun add(layerId: String, sourceId: String, weatherLayer: String, time: Instant)
    fun removeLayerIfPresent(layerId: String): Boolean
    fun removeSourceIfPresent(sourceId: String): Boolean
}

private class MapLibreInamhiOverlayStyle(private val style: Style) : InamhiOverlayStyle {
    override fun add(layerId: String, sourceId: String, weatherLayer: String, time: Instant) {
        val tiles = TileSet("2.2.0", InamhiWmsTiles.url(weatherLayer, time))
        style.addSource(RasterSource(sourceId, tiles, 256))
        // Visible over the base map: rain stronger, temperature/wind lighter so streets still read.
        val opacity = when (weatherLayer) {
            InamhiLayers.PRECIPITATION_3H -> 0.65f
            else -> 0.45f
        }
        val overlay = RasterLayer(layerId, sourceId).withProperties(rasterOpacity(opacity))
        if (style.getLayer("waterway_line_label") != null) {
            style.addLayerBelow(overlay, "waterway_line_label")
        } else {
            style.addLayer(overlay)
        }
    }

    override fun removeLayerIfPresent(layerId: String): Boolean {
        val overlay = style.getLayer(layerId) ?: return true
        overlay.setProperties(visibility(Property.NONE))
        return style.removeLayer(layerId)
    }

    override fun removeSourceIfPresent(sourceId: String): Boolean =
        style.getSource(sourceId) == null || style.removeSource(sourceId)
}

/** Instancia exclusiva de un estilo; nunca comparte fechas entre mapas o vistas. */
internal class InamhiMapOverlay(private val style: InamhiOverlayStyle) {
    constructor(style: Style) : this(MapLibreInamhiOverlayStyle(style))

    private data class Entry(val source: String, val layer: String, val time: Instant)
    private val active = mutableMapOf<String, Entry>()
    private val owned = mutableMapOf<String, MutableList<Entry>>()
    private var sequence = 0L

    fun forecastTime(layer: String): Instant? = active[layer]?.time

    private fun remove(entry: Entry) {
        check(style.removeLayerIfPresent(entry.layer))
        check(style.removeSourceIfPresent(entry.source))
    }

    fun clear(layer: String) {
        require(layer in InamhiLayers.all)
        val entries = owned[layer] ?: return
        var failure: Exception? = null
        entries.toList().forEach { entry ->
            try {
                remove(entry)
                entries.remove(entry)
                if (active[layer] == entry) active.remove(layer)
            } catch (error: Exception) {
                failure = error
            }
        }
        failure?.let { throw it }
        active.remove(layer)
    }

    fun discardExpired(layer: String, now: Instant) {
        val entries = owned[layer] ?: return
        entries.toList().filter { it.time.isBefore(now) }.forEach { entry ->
            remove(entry)
            entries.remove(entry)
            if (active[layer] == entry) active.remove(layer)
        }
    }

    fun apply(layer: String, time: Instant?) {
        require(layer in InamhiLayers.all)
        if (time == null) {
            clear(layer)
            return
        }
        val current = active[layer]
        if (current?.time == time) {
            // A previous replacement may have become active before cleanup of the
            // old source failed. Retry stale-entry cleanup instead of returning early.
            val entries = owned[layer] ?: return
            var failure: Exception? = null
            entries.toList().filter { it != current }.forEach { stale ->
                try {
                    remove(stale)
                    entries.remove(stale)
                } catch (error: Exception) {
                    failure = error
                }
            }
            failure?.let { throw it }
            return
        }
        val prefix = "alerta-ec-${layer.substringAfter(':')}-${++sequence}"
        val entry = Entry("$prefix-source", "$prefix-layer", time)
        val entries = owned.getOrPut(layer) { mutableListOf() }
        entries.add(entry)
        try {
            style.add(entry.layer, entry.source, layer, time)
        } catch (error: Exception) {
            try {
                remove(entry)
                entries.remove(entry)
            } catch (cleanup: Exception) {
                error.addSuppressed(cleanup)
            }
            throw error
        }
        active[layer] = entry
        // La sustitución solo retira la anterior después de crear la nueva.
        entries.toList().filter { it != entry }.forEach { previous ->
            remove(previous)
            entries.remove(previous)
        }
    }
}
