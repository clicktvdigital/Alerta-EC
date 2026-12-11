package org.breezyweather.background.location

import breezyweather.domain.location.model.LocationAddressInfo
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class EcuadorTerritoryNormalizationTest {

    @Test
    fun metropolitanDistrictBecomesQuito() {
        normalizeTerritoryName("Distrito Metropolitano de Quito") shouldBe "Quito"
        normalizeTerritoryName("DISTRITO METROPOLITANO DE QUITO") shouldBe "Quito"
    }

    @Test
    fun repeatedQuitoCollapsesToOne() {
        normalizeTerritoryName("Quito, Quito") shouldBe "Quito"
        normalizeTerritoryName("Quito, Quito, Quito") shouldBe "Quito"
        normalizeTerritoryName("   ") shouldBe null
    }

    @Test
    fun cantonIsNormalizedAndAdministrativeLineHasQuitoOnce() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(
                countryCode = "EC",
                admin2 = "Distrito Metropolitano de Quito",
                city = "Quito",
                locality = "Quito",
            )
        )
        result.canton shouldBe "Quito"
        result.locality shouldBe null
        result.administrativeLine.orEmpty().split(", ").count { it == "Quito" } shouldBe 1
    }

    @Test
    fun atucuchoCoordinatesResolveToOfficialTerritory() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(
                countryCode = "EC",
                latitude = -0.1145,
                longitude = -78.5165,
                admin2 = "Distrito Metropolitano de Quito",
            )
        )
        result.sector shouldBe "Atucucho · Sector Unión y Paz"
        result.neighborhood shouldBe "Atucucho"
        result.parish shouldBe "Cochapamba"
        result.ecclesiasticalParish shouldBe "Padre Damián de Molokai"
        result.administrativeZone shouldBe "Eugenio Espejo"
        result.canton shouldBe "Quito"
        result.postalCode shouldBe "170528"
    }

    @Test
    fun sanJoseAndOsmPostalAreReplacedInsideAtucucho() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(
                countryCode = "EC",
                latitude = -0.1145,
                longitude = -78.5165,
                quarter = "San José",
                postalCode = "170308",
                city = "Quito",
            )
        )
        result.sector shouldBe "Atucucho · Sector Unión y Paz"
        result.neighborhood shouldBe "Atucucho"
        result.postalCode shouldBe "170528"
    }

    @Test
    fun officialAtucuchoPostalAlsoSelectsTheCanonicalSector() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(countryCode = "EC", postalCode = "170528")
        )
        result.sector shouldBe "Atucucho · Sector Unión y Paz"
        result.postalCode shouldBe "170528"
    }
}
