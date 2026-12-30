package org.breezyweather.background.updater

import java.io.File
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class OtaReadyPolicyTest {
    @TempDir
    lateinit var cache: File

    @Test
    fun rejectsStaleVersionMissingFileWrongLengthAndLegacySharedPath() {
        val sha = "a".repeat(64)
        val updates = File(cache, "updates").apply { mkdirs() }
        val file = File(updates, OtaDownloadResumePolicy.partialFileName(sha).removeSuffix(".part"))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, sha, 3, 142, 141))
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertEquals(file.canonicalFile, OtaReadyPolicy.verifiedFile(cache, file.path, sha, 3, 142, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, sha, 3, 141, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, sha, 4, 142, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, "b".repeat(64), 3, 142, 141))
        val legacy = File(updates, "Alerta-EC-update.apk").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        assertNull(OtaReadyPolicy.verifiedFile(cache, legacy.path, sha, 3, 142, 141))
    }

    @Test
    fun rejectsMalformedManifestIdentityBeforeUsingAReadyFile() {
        val sha = "a".repeat(64)
        val updates = File(cache, "updates").apply { mkdirs() }
        val file = File(updates, OtaDownloadResumePolicy.partialFileName(sha).removeSuffix(".part"))
            .apply { writeBytes(byteArrayOf(1, 2, 3)) }

        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, "a".repeat(63), 3, 142, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, "g".repeat(64), 3, 142, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, sha, 0, 142, 141))
        assertNull(OtaReadyPolicy.verifiedFile(cache, file.path, sha, 3, 141, 141))
    }

    private data class Work(val name: String, val active: Boolean = false, val version: Int? = null, val failed: Boolean = false)

    private fun select(vararg works: Work) =
        OtaReadyPolicy.select(works.toList(), { it.active }, { it.version }, { it.failed })

    @Test
    fun activeDownloadWinsOverOldCompletedAndFailedRecords() {
        val old = Work("old", version = 142)
        val running = Work("running", active = true)
        assertEquals(running, select(Work("failed", failed = true), old, running))
    }

    @Test
    fun highestValidVersionWinsAndInvalidRecordsCannotBecomeReady() {
        val latest = Work("latest", version = 143)
        assertEquals(latest, select(Work("failed", failed = true), latest, Work("older", version = 142)))
        assertNull(select(Work("invalid")))
    }
}
