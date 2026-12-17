/*
 * ALERTA EC: acceso voluntario a la sección de aportes.
 * Basado en Breezy Weather (LGPL-3.0); se conservan sus atribuciones.
 */
package org.breezyweather.ui.main.adapters.main.holder

import android.content.Context
import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import breezyweather.domain.location.model.Location
import org.breezyweather.ui.support.SupportSection
import org.breezyweather.ui.theme.ThemeManager
import org.breezyweather.ui.theme.compose.BreezyWeatherTheme
import org.breezyweather.ui.theme.resource.providers.ResourceProvider
import org.breezyweather.ui.common.widgets.NeonButton

/** Invitación voluntaria después de la información meteorológica prioritaria; accesible con D-pad. */
class DonationsViewHolder(
    private val composeView: ComposeView,
) : AbstractMainViewHolder(composeView) {

    val cardView: ComposeView
        get() = composeView

    override fun openFromRemote(): Boolean {
        composeView.isFocusableInTouchMode = true
        composeView.post {
            composeView.focusSearch(View.FOCUS_DOWN)?.requestFocus()
        }
        return true
    }

    override fun collapseFromRemote() {
        composeView.clearFocus()
    }

    override fun onBindView(
        context: Context,
        location: Location,
        provider: ResourceProvider,
        listAnimationEnabled: Boolean,
        itemAnimationEnabled: Boolean,
    ) {
        super.onBindView(context, location, provider, listAnimationEnabled, itemAnimationEnabled)
        composeView.setContent {
            BreezyWeatherTheme(!ThemeManager.isLightTheme(context, location)) {
                DonationsPanel()
            }
        }
    }

    @Composable
    private fun DonationsPanel() {
        val expanded = rememberSaveable { mutableStateOf(false) }
        ElevatedCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "❤️ Apoya ALERTA EC 🇪🇨",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Proyecto ecuatoriano, independiente y gratuito. Tu aporte voluntario ayuda a mantener y mejorar ALERTA EC.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "☕ Café: $1   ·   🍲 Encebollado: $3   ·   💚 $5   ·   🦅 $10",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Aporte 100 % voluntario. No hay cobros automáticos y colaborar no cambia la prioridad de ninguna alerta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                NeonButton(
                    onClick = { expanded.value = !expanded.value },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (expanded.value) "Cerrar opciones de aporte ▲" else "Ver opciones para colaborar ▼")
                }
                if (expanded.value) {
                    Text(
                        text = "Valores sugeridos, no cobros automáticos. Comprueba el importe y el destinatario al pagar.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    // Reutiliza los QR y enlaces existentes; no duplica la lógica de pago.
                    SupportSection()
                }
            }
        }
    }
}
