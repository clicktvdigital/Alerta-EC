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

    @Test
    fun launcherStateFailureUsesRecoverableFallback() {
        assertEquals(
            "La función no está disponible ahora. Vuelve a intentarlo.",
            ReportAttachmentPolicy.attachmentActionFailureMessage(
                IllegalStateException("fragment is not resumed"),
                "No hay selector de archivos disponible en este dispositivo"
            )
        )
        assertEquals(
            "No se dispone de permiso para abrir esta función",
            ReportAttachmentPolicy.attachmentActionFailureMessage(
                SecurityException("permission denied"),
                "No hay cámara disponible en este dispositivo"
            )
        )
        assertNull(
            ReportAttachmentPolicy.attachmentActionFailureMessage(
                IllegalArgumentException("unexpected"),
                "No hay selector de archivos disponible en este dispositivo"
            )
        )
    }
}
