package org.breezyweather.background.location

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AdvancedLocationSnapshotTest {
    @Test
    fun normalizesNegativeAndOverflowHeadingDegrees() {
        AdvancedLocationSnapshot(headingDegrees = -90f).headingCardinal shouldBe "O"
        AdvancedLocationSnapshot(headingDegrees = 360f).headingCardinal shouldBe "N"
        AdvancedLocationSnapshot(headingDegrees = 450f).headingCardinal shouldBe "E"
    }

    @Test
    fun keepsDirectionNameAndCardinalInSync() {
        val snapshot = AdvancedLocationSnapshot(headingDegrees = -45f)
        snapshot.headingDirectionName shouldBe "Noroccidente"
        snapshot.headingCardinal shouldBe "NO"
    }
}
