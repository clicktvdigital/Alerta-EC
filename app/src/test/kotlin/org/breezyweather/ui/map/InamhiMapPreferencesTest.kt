package org.breezyweather.ui.map

import android.content.Context
import android.content.SharedPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InamhiMapPreferencesTest {
    private val context = mockk<Context>()
    private val prefs = mockk<SharedPreferences>()
    private val legacy = mockk<SharedPreferences>()
    private val editor = mockk<SharedPreferences.Editor>(relaxed = true)

    init {
        every { context.getSharedPreferences("alerta_ec_inamhi_map", Context.MODE_PRIVATE) } returns prefs
        every { context.getSharedPreferences("alerta_ec_map_layers", Context.MODE_PRIVATE) } returns legacy
        every { legacy.contains(any()) } returns false
        // SharedPreferences returns the supplied default when a key is absent.
        every { prefs.getBoolean(any(), any()) } answers { secondArg<Boolean>() }
    }

    @Test
    fun missingPreferencesUseTheDocumentedLayerDefaults() {
        val selection = InamhiMapPreferences.read(context)

        assertTrue(selection.rain3h)
        assertTrue(selection.rain24h)
        assertTrue(selection.temperature)
        assertFalse(selection.temperature1h)
        assertFalse(selection.wind3h)
        assertFalse(selection.humidity1h)
        verify(exactly = 0) { prefs.edit() }
    }

    @Test
    fun savedDisabledPreferencesAreRespected() {
        every { prefs.getBoolean(any(), any()) } returns false

        val selection = InamhiMapPreferences.read(context)

        InamhiLayers.all.forEach { assertFalse(selection.enabled(it)) }
        verify(exactly = 0) { prefs.edit() }
    }

    @Test
    fun legacyValueCannotOverwriteCurrentChoice() {
        every { legacy.contains("inamhi_rain_3h_enabled") } returns true
        every { prefs.contains("rain_visible") } returns true
        every { prefs.getBoolean("rain_visible", true) } returns false
        every { legacy.edit() } returns editor
        every { editor.remove(any()) } returns editor

        assertFalse(InamhiMapPreferences.read(context).rain3h)

        verify(exactly = 0) { prefs.edit() }
        verify { editor.remove("inamhi_rain_3h_enabled") }
    }

    @Test
    fun legacyRainPreferenceMigratesWhenCurrentValueIsMissing() {
        every { legacy.contains("inamhi_rain_3h_enabled") } returns true
        every { legacy.getBoolean("inamhi_rain_3h_enabled", true) } returns false
        every { prefs.contains("rain_visible") } returns false
        every { prefs.getBoolean("rain_visible", true) } returns false
        every { prefs.edit() } returns editor
        every { editor.putBoolean("rain_visible", false) } returns editor
        every { legacy.edit() } returns editor
        every { editor.remove("inamhi_rain_3h_enabled") } returns editor

        assertFalse(InamhiMapPreferences.read(context).rain3h)

        verify { editor.putBoolean("rain_visible", false) }
        verify { editor.remove("inamhi_rain_3h_enabled") }
    }
}
