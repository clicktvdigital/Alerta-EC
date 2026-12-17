package org.breezyweather.alertaec

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class AlertaEcWeatherPresentationTest {
    @Test
    fun labelsProviderConditionForEcuador() {
        assertEquals(
            "Condición informada por el proveedor: Lluvia",
            AlertaEcWeatherPresentation.currentConditionText("EC", "Lluvia"),
        )
    }

    @Test
    fun leavesOtherCountriesUnchanged() {
        assertEquals(
            "Rain",
            AlertaEcWeatherPresentation.currentConditionText("US", "Rain"),
        )
    }

    @Test
    fun ignoresBlankProviderText() {
        assertNull(AlertaEcWeatherPresentation.currentConditionText("EC", "  "))
        assertNull(AlertaEcWeatherPresentation.currentConditionText("EC", null))
    }
}
