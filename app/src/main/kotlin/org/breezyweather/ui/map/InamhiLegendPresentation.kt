package org.breezyweather.ui.map

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object InamhiLegendPresentation {
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-EC"))
        .withZone(ZoneId.of("America/Guayaquil"))

    fun source(official: Boolean, forecastTime: Instant?, now: Instant): String = buildString {
        append("Fuente: INAMHI · ")
        append(if (official) "leyenda del proveedor" else "rango orientativo")
        forecastTime?.takeUnless { it.isBefore(now) }?.let { append(" · fecha WMS: ").append(formatter.format(it)) }
    }

    fun otherLayers(active: List<String>): String? =
        active.drop(1).takeIf { it.isNotEmpty() }?.joinToString(prefix = "También: ") { InamhiLayers.title(it) }
}
