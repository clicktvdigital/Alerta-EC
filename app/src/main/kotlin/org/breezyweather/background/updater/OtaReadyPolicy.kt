package org.breezyweather.background.updater

import java.io.File

internal object OtaReadyPolicy {
    /** The recorded result must correspond to the exact asset that this worker verified. */
    fun verifiedFile(
        cacheDir: File,
        path: String?,
        sha256: String?,
        bytes: Long,
        versionCode: Int,
        installedVersionCode: Int,
    ): File? {
        if (path.isNullOrBlank() || sha256 == null || bytes <= 0 || versionCode <= installedVersionCode) return null
        return runCatching {
            val assetName = OtaDownloadResumePolicy.partialFileName(sha256).removeSuffix(".part")
            val expected = File(File(cacheDir, "updates"), assetName).canonicalFile
            val actual = File(path).canonicalFile
            actual.takeIf { it == expected && it.isFile && it.length() == bytes }
        }.getOrNull()
    }

    /** WorkManager does not promise historical records are returned newest first. */
    fun <T> select(items: List<T>, active: (T) -> Boolean, validVersion: (T) -> Int?, failed: (T) -> Boolean): T? =
        items.firstOrNull(active)
            ?: items.mapNotNull { item -> validVersion(item)?.let { item to it } }.maxByOrNull { it.second }?.first
            ?: items.firstOrNull(failed)
}
