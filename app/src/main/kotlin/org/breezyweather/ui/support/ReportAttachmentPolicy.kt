package org.breezyweather.ui.support

/** Never share an attachment when its size is unknown, empty, or beyond the published limit. */
internal object ReportAttachmentPolicy {
    private const val MAX_ATTACHMENT_BYTES = 50L * 1024L * 1024L

    fun hasValidSize(bytes: Long?): Boolean =
        bytes != null && bytes in 1L..MAX_ATTACHMENT_BYTES
}
