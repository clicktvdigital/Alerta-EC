package org.breezyweather.alertaec

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Presentación estable de presión para la tarjeta principal de ALERTA EC. */
object AlertaEcPressurePresentation {
    private val symbols = DecimalFormatSymbols(Locale.forLanguageTag("es-EC"))
    private val oneDecimal = DecimalFormat("0.0", symbols).apply {
        isGroupingUsed = false
    }

    fun hPa(value: Double): String = oneDecimal.format(value)

    fun mmHgFromHpa(value: Double): Double = value * 760.0 / 1013.25

    fun mmHg(value: Double): String = hPa(mmHgFromHpa(value))
}
