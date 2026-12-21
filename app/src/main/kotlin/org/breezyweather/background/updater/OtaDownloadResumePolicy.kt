package org.breezyweather.background.updater

/** Only reuse a strict partial download of the same manifest asset. */
internal object OtaDownloadResumePolicy {
    fun partialFileName(sha256: String): String {
        require(sha256.matches(Regex("[0-9a-f]{64}")))
        return "Alerta-EC-$sha256.apk.part"
    }

    fun resumeOffset(partialBytes: Long, expectedBytes: Long): Long =
        if (partialBytes > 0L && partialBytes < expectedBytes) partialBytes else 0L

    /** An open-ended Range must contain exactly the remaining bytes of this asset. */
    fun matchesRange(header: String?, offset: Long, total: Long): Boolean {
        if (offset <= 0 || offset >= total || header == null) return false
        val match = Regex("bytes ([0-9]+)-([0-9]+)/([0-9]+)").matchEntire(header.trim()) ?: return false
        return match.groupValues[1].toLongOrNull() == offset &&
            match.groupValues[2].toLongOrNull() == total - 1 &&
            match.groupValues[3].toLongOrNull() == total
    }
}
