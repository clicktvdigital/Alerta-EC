package org.breezyweather.background.updater

/**
 * Notification delivery is auxiliary to OTA detection. A missing notification permission,
 * a vendor-specific notification failure or a broken channel must never discard the update
 * result that the UI needs to show its download/install dialog.
 */
internal object AppUpdateNotificationPolicy {
    inline fun <T> preserveResult(result: T, notify: () -> Unit): T {
        runCatching(notify).onFailure {
            android.util.Log.w("AlertaEcOTA", "No se pudo mostrar el aviso de actualización", it)
        }
        return result
    }
}
