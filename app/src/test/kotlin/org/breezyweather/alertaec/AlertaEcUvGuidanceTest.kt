package org.breezyweather.alertaec

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

class AlertaEcUvGuidanceTest {
    @Test
    fun `uses requested UV bands without temperature inference`() {
        AlertaEcUvGuidance.level(2.0) shouldBe "bajo"
        AlertaEcUvGuidance.level(3.0) shouldBe "moderado"
        AlertaEcUvGuidance.level(6.0) shouldBe "alto"
        AlertaEcUvGuidance.level(8.0) shouldBe "muy alto"
        AlertaEcUvGuidance.level(11.0) shouldBe "extremo"
        AlertaEcUvGuidance.level(null).shouldBeNull()
        AlertaEcUvGuidance.level(Double.NaN).shouldBeNull()
    }

    @Test
    fun `recommendations become stronger as measured UV increases`() {
        AlertaEcUvGuidance.recommendation(3.0) shouldContain "SPF 30"
        AlertaEcUvGuidance.recommendation(8.0) shouldContain "Reduce la exposición"
        AlertaEcUvGuidance.recommendation(11.0) shouldContain "Evita permanecer"
        AlertaEcUvGuidance.recommendation(null).shouldBeNull()
    }
}
