package org.breezyweather.alertaec

/**
 * Makes the provenance of the home-screen condition explicit in Ecuador.
 * A provider's condition code/text is not a local rain-gauge measurement.
 */
object AlertaEcWeatherPresentation {
    fun currentConditionText(countryCode: String?, providerText: String?): String? {
        val text = providerText?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (countryCode.equals("EC", ignoreCase = true)) {
            "Condición informada por el proveedor: $text"
        } else {
            text
        }
    }
}
