package org.breezyweather.domain.location.model

import breezyweather.domain.location.model.Location

/** Etiqueta única para Home, notificaciones y widgets. No modifica coordenadas ni el modelo guardado. */
internal object AlertaEcLocationLabel {
    fun primary(location: Location): String {
        val manual = location.customName?.trim()?.takeIf { it.isNotEmpty() }
        if (manual != null) return appendCity(manual, location.city)

        return location.geographicName.trim().takeIf { it.isNotEmpty() }?.let { deduplicate(it) }
            ?: location.city.trim().takeIf { it.isNotEmpty() }
            ?: "Ubicación no disponible"
    }

    private fun appendCity(local: String, city: String): String {
        val cleanLocal = deduplicate(local)
        val cleanCity = city.trim()
        return if (cleanCity.isNotEmpty() && !cleanLocal.split(Regex("[,·]" )).any { normalized(it) == normalized(cleanCity) }) {
            "$cleanLocal, $cleanCity"
        } else cleanLocal
    }
    private fun normalized(value: String): String =
        java.text.Normalizer.normalize(value.trim(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").lowercase(java.util.Locale.ROOT)

    internal fun deduplicate(value: String): String =
        value.split(Regex("[,·]")).map { it.trim() }.filter { it.isNotEmpty() }
            .distinctBy(::normalized).joinToString(", ")
}
