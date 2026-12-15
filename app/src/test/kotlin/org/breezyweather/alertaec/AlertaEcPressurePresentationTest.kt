package org.breezyweather.alertaec

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AlertaEcPressurePresentationTest {
    @Test
    fun `converts hPa to mmHg using the standard relation`() {
        assertEquals(760.0, AlertaEcPressurePresentation.mmHgFromHpa(1013.25), 0.0001)
        assertEquals(761.7, AlertaEcPressurePresentation.mmHgFromHpa(1015.5), 0.1)
    }

    @Test
    fun `formats pressure with one decimal and no grouping`() {
        AlertaEcPressurePresentation.hPa(1015.5) shouldBe "1015,5"
        AlertaEcPressurePresentation.mmHg(1015.5) shouldBe "761,7"
    }
}
