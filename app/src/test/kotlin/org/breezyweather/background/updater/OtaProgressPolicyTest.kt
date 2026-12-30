package org.breezyweather.background.updater

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class OtaProgressPolicyTest {
    @Test
    fun acceptsOnlyTheInclusivePercentageRange() {
        assertEquals(0, OtaProgressPolicy.displayPercentage(0))
        assertEquals(100, OtaProgressPolicy.displayPercentage(100))
        assertEquals(42, OtaProgressPolicy.displayPercentage(42))
        assertNull(OtaProgressPolicy.displayPercentage(-1))
        assertNull(OtaProgressPolicy.displayPercentage(101))
    }
}
