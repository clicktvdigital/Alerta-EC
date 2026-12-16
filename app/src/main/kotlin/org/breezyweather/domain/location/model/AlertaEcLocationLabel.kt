package org.breezyweather.domain.location.model

import org.breezyweather.background.location.EcuadorAddressMapper
import breezyweather.domain.location.model.Location

/** Etiqueta única para Home, notificaciones y widgets. No modifica coordenadas ni el modelo guardado. */
internal object AlertaEcLocationLabel {
    fun primary(location: Location): String {
        val manual = location.customName?.trim()?.takeIf { it.isNotEmpty() }
        if (manual != null) return appendCity(manual, location.city)

        // En la zona validada de Atucucho, el sector oficial de las
        // coordenadas tiene prioridad sobre una dirección antigua del geocoder.
        if (EcuadorAddressMapper.isAtucuchoCoordinates(location.latitude, location.longitude)) {
            return appendCity("Atucucho", location.city)
        }

        return location.geographicName.trim().takeIf { it.isNotEmpty() }
            ?: location.city.trim().takeIf { it.isNotEmpty() }
            ?: "Ubicación no disponible"
    }

    private fun appendCity(local: String, city: String): String {
        val cleanLocal = local.trim()
        val cleanCity = city.trim()
        return if (cleanCity.isNotEmpty() && !cleanLocal.equals(cleanCity, ignoreCase = true)) {
            "$cleanLocal, $cleanCity"
        } else cleanLocal
    }
}
