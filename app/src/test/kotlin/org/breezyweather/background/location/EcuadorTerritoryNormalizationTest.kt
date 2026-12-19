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
    fun coordinatesAloneDoNotInventAtucuchoTerritory() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(
                countryCode = "EC",
                latitude = -0.1145,
                longitude = -78.5165,
                admin2 = "Distrito Metropolitano de Quito",
            )
        )
        result.sector shouldBe null
        result.neighborhood shouldBe null
        result.parish shouldBe null
        result.canton shouldBe "Quito"
        result.postalCode shouldBe "170150"
    }

    @Test
    fun coordinatesDoNotReplaceExplicitSectorOrPostalCode() {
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
        result.sector shouldBe "San José"
        result.neighborhood shouldBe null
        result.postalCode shouldBe "170308"
    }

    @Test
    fun postalCodeAloneDoesNotInventAtucuchoSector() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(countryCode = "EC", postalCode = "170528")
        )
        result.sector shouldBe null
        result.neighborhood shouldBe null
        result.postalCode shouldBe "170528"
    }

    @Test
    fun explicitAtucuchoAddressAndMatchingCoordinatesResolveMicroZone() {
        val result = EcuadorAddressMapper.fromAddressInfo(
            LocationAddressInfo(
                countryCode = "EC",
                latitude = -0.1145,
                longitude = -78.5165,
                neighborhood = "Atucucho",
                city = "Quito",
            )
        )
        result.sector shouldBe "Atucucho · Sector Unión y Paz"
        result.neighborhood shouldBe "Atucucho"
        result.parish shouldBe "Cochapamba"
        result.administrativeZone shouldBe "Eugenio Espejo"
        result.canton shouldBe "Quito"
        result.postalCode shouldBe "170528"
    }
}
