package org.breezyweather.background.updater

import android.content.Context
import androidx.work.WorkInfo
import org.breezyweather.BuildConfig
import java.io.File

internal object OtaWorkSelection {
    data class Ready(
        val file: File,
        val version: String,
        val info: String,
        val versionCode: Int,
        val sha256: String,
        val bytes: Long,
    )

    fun isActive(work: WorkInfo?): Boolean = work != null && work.state in setOf(
        WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING, WorkInfo.State.BLOCKED,
    )

    fun ready(context: Context, work: WorkInfo?): Ready? {
        if (work == null || work.state != WorkInfo.State.SUCCEEDED) return null
        val output = work.outputData
        val version = output.getString(AppUpdateDownloadWorker.KEY_VERSION)?.takeIf { it.isNotBlank() } ?: return null
        val versionCode = output.getInt(AppUpdateDownloadWorker.KEY_VERSION_CODE, 0)
        val sha256 = output.getString(AppUpdateDownloadWorker.KEY_SHA256) ?: return null
        val bytes = output.getLong(AppUpdateDownloadWorker.KEY_BYTES, 0L)
        val file = OtaReadyPolicy.verifiedFile(
            context.cacheDir, output.getString(AppUpdateDownloadWorker.KEY_APK_PATH),
            sha256, bytes, versionCode, BuildConfig.VERSION_CODE,
        ) ?: return null
        return Ready(file, version, output.getString(AppUpdateDownloadWorker.KEY_INFO).orEmpty(), versionCode, sha256, bytes)
    }

    fun stillValid(context: Context, ready: Ready): Boolean =
        OtaReadyPolicy.verifiedFile(
            context.cacheDir, ready.file.path, ready.sha256, ready.bytes, ready.versionCode, BuildConfig.VERSION_CODE,
        ) != null

    fun select(context: Context, items: List<WorkInfo>): WorkInfo? =
        OtaReadyPolicy.select(items, ::isActive, { ready(context, it)?.versionCode }, { it.state == WorkInfo.State.FAILED })
}
