package org.breezyweather.background.updater

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class OtaDownloadResumePolicyTest {
    @Test
    fun partialNamesAreBoundToAssetHash() {
        val first = "a".repeat(64)
        val second = "b".repeat(64)
        assertNotEquals(OtaDownloadResumePolicy.partialFileName(first), OtaDownloadResumePolicy.partialFileName(second))
        assertThrows(IllegalArgumentException::class.java) { OtaDownloadResumePolicy.partialFileName("../bad") }
    }

    @Test
    fun resumesOnlyStrictlyIncompleteFiles() {
        assertEquals(0L, OtaDownloadResumePolicy.resumeOffset(0, 1000))
        assertEquals(500L, OtaDownloadResumePolicy.resumeOffset(500, 1000))
        assertEquals(0L, OtaDownloadResumePolicy.resumeOffset(1000, 1000))
        assertEquals(0L, OtaDownloadResumePolicy.resumeOffset(1500, 1000))
    }

    @Test
    fun validatesRangeStartEndAndAssetLength() {
        assertTrue(OtaDownloadResumePolicy.matchesRange("bytes 500-999/1000", 500, 1000))
        listOf(null, "bytes 0-999/1000", "bytes 500-999/2000", "bytes 500-900/1000", "bytes 500-999/*")
            .forEach { assertFalse(OtaDownloadResumePolicy.matchesRange(it, 500, 1000)) }
        assertFalse(OtaDownloadResumePolicy.matchesRange("bytes 0-999/1000", 0, 1000))
    }
}
