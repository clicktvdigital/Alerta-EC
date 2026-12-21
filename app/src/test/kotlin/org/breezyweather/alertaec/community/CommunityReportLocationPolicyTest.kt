package org.breezyweather.alertaec.community

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CommunityReportLocationPolicyTest {
    private val now = 1_000_000L

    @Test
    fun consentIsRequiredAndOnlyRoundedZoneIsShared() {
        assertNull(CommunityReportLocationPolicy.zoneForQuery(false, -0.1234, -78.4567, now, now))
        val zone = requireNotNull(CommunityReportLocationPolicy.zoneForQuery(true, -0.1234, -78.4567, now, now))
        assertEquals(-0.12, zone.latitude)
        assertEquals(-78.46, zone.longitude)
    }

    @Test
    fun invalidOrStaleCoordinatesCannotMakeNearbyQuery() {
        assertNull(CommunityReportLocationPolicy.zoneForQuery(true, -0.1, -78.0, now - 600_001, now))
        assertNull(CommunityReportLocationPolicy.zoneForQuery(true, -0.1, -78.0, now + 1, now))
        assertNull(CommunityReportLocationPolicy.zoneForQuery(true, Double.NaN, -78.0, now, now))
        assertNull(CommunityReportLocationPolicy.zoneForQuery(true, 91.0, -78.0, now, now))
    }

    @Test
    fun nationalQueryHasNoCoordinateFiltersAndLocalSampleFilteringIsConservative() {
        assertEquals("", CommunityReportLocationPolicy.filters(null, null))
        assertTrue(CommunityReportLocationPolicy.filters(-0.1, -78.0).contains("latitude=gte"))
        assertTrue(CommunityReportLocationPolicy.isNearby(-0.1, -78.0, -0.2, -78.1))
        assertFalse(CommunityReportLocationPolicy.isNearby(-0.1, -78.0, null, null))
        assertFalse(CommunityReportLocationPolicy.isNearby(-0.1, -78.0, -1.0, -78.0))
    }
}
