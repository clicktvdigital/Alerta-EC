package org.breezyweather.ui.support

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ReportAttachmentPolicyTest {
    @Test
    fun acceptsOnlyKnownNonEmptySizesWithinLimit() {
        val limit = 50L * 1024L * 1024L
        assertTrue(ReportAttachmentPolicy.hasValidSize(1L))
        assertTrue(ReportAttachmentPolicy.hasValidSize(limit))
        assertFalse(ReportAttachmentPolicy.hasValidSize(limit + 1L))
        assertFalse(ReportAttachmentPolicy.hasValidSize(0L))
        assertFalse(ReportAttachmentPolicy.hasValidSize(-1L))
        assertFalse(ReportAttachmentPolicy.hasValidSize(null))
    }
}
