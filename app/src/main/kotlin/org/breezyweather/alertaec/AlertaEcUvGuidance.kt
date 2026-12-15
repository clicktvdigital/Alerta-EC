package org.breezyweather.alertaec

/**
 * Pure UV interpretation. It deliberately has no temperature or sky-condition fallback:
 * UV must come from a provider measurement/forecast, never from an estimate.
 */
internal object AlertaEcUvGuidance {
    fun valid(index: Double?): Double? = index?.takeIf { it.isFinite() && it >= 0.0 }

    fun level(index: Double?): String? = when (valid(index)) {
        null -> null
        in 0.0..2.9 -> "bajo"
        in 3.0..5.9 -> "moderado"
        in 6.0..7.9 -> "alto"
        in 8.0..10.9 -> "muy alto"
        else -> "extremo"
    }

    fun recommendation(index: Double?): String? = when (level(index)) {
        null -> null
        "bajo" -> "Protección habitual; permanece atento a cambios del índice UV."
        "moderado" -> "Busca sombra, cubre la piel, usa gafas UV y protector solar de amplio espectro SPF 30 o superior."
        "alto" -> "Usa protector solar de amplio espectro SPF 30 o superior, gorra y gafas UV; limita la exposición prolongada."
        "muy alto" -> "Reduce la exposición directa, busca sombra y refuerza la protección con protector solar SPF 30 o superior, gorra y gafas UV."
        else -> "Evita permanecer bajo el sol; busca sombra y refuerza la protección con protector solar durante las horas de mayor radiación."
    }
}
