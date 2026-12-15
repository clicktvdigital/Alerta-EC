package org.breezyweather.ui.main.adapters.main.holder

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import breezyweather.domain.location.model.Location
import org.breezyweather.ui.support.AlertaEcFeedbackEntry
import org.breezyweather.ui.support.TvCardActions
import org.breezyweather.ui.theme.ThemeManager
import org.breezyweather.ui.theme.compose.BreezyWeatherTheme
import org.breezyweather.ui.theme.resource.providers.ResourceProvider

/**
 * Bloque estable de Inicio: el mapa y los formularios se abren fuera del RecyclerView.
 *
 * No se vuelve a crear la composición cuando RecyclerView enlaza de nuevo el mismo bloque
 * por una actualización de datos meteorológicos. Esto conserva el foco y el estado de
 * navegación, algo especialmente importante con un mando de Android TV.
 */
class InamhiMapViewHolder(private val composeView: ComposeView) : AbstractMainViewHolder(composeView) {
    private var contentKey: ContentKey? = null

    init {
        composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeView.tag = TvCardActions.TAG_MAP
        composeView.descendantFocusability = android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS
    }

    override fun openFromRemote(): Boolean {
        composeView.isFocusableInTouchMode = true
        composeView.post {
            composeView.focusSearch(android.view.View.FOCUS_DOWN)?.requestFocus()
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
        itemAnimationEnabled: Boolean
    ) {
        super.onBindView(context, location, provider, listAnimationEnabled, itemAnimationEnabled)
        val key = ContentKey(
            locationId = location.formattedId,
            isLightTheme = ThemeManager.isLightTheme(context, location),
            configurationSignature = context.resources.configuration.toString()
        )
        if (contentKey == key) return

        contentKey = key
        composeView.setContent {
            BreezyWeatherTheme(!key.isLightTheme) {
                AlertaEcFeedbackEntry(context)
            }
        }
    }

    private data class ContentKey(
        val locationId: String,
        val isLightTheme: Boolean,
        val configurationSignature: String
    )
}
