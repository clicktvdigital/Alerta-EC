package org.breezyweather.ui.support

import android.content.ActivityNotFoundException

/** Never share an attachment when its size is unknown, empty, or beyond the published limit. */
internal object ReportAttachmentPolicy {
    private const val MAX_ATTACHMENT_BYTES = 50L * 1024L * 1024L

    fun hasValidSize(bytes: Long?): Boolean =
        bytes != null && bytes in 1L..MAX_ATTACHMENT_BYTES

    /**
     * Converts launcher failures into user-facing, recoverable messages.
     *
     * ActivityResultLauncher.launch can fail with IllegalStateException when a dialog is no
     * longer resumed (for example after a remote BACK during a transition). Unknown failures are
     * deliberately not swallowed so programming errors still surface during tests.
     */
    fun attachmentActionFailureMessage(error: Throwable, noHandlerMessage: String): String? = when (error) {
        is ActivityNotFoundException -> noHandlerMessage
        is SecurityException -> "No se dispone de permiso para abrir esta función"
        is IllegalStateException -> "La función no está disponible ahora. Vuelve a intentarlo."
        else -> null
    }
}
