package com.sentia.app.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Contraste WCAG AA (≥ 4.5:1) de los pares de texto que usan los componentes. */
class ThemeContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    private fun schemePairs(s: ColorScheme) = mapOf(
        "onPrimary/primary" to (s.onPrimary to s.primary),
        "primary/surfaceContainerHigh" to (s.primary to s.surfaceContainerHigh),
        "onSurface/surface" to (s.onSurface to s.surface),
        "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface),
        "onSurfaceVariant/surfaceContainerLowest" to (s.onSurfaceVariant to s.surfaceContainerLowest),
        "onSurface/surfaceContainerHigh" to (s.onSurface to s.surfaceContainerHigh),
        "error/surfaceContainerLowest" to (s.error to s.surfaceContainerLowest),
    )

    private fun extraPairs(c: SentiaColors, canvas: Color) = mapOf(
        // privacyContainer es translúcido en claro: se compone sobre el lienzo.
        "onPrivacy/privacy" to (c.onPrivacyContainer to c.privacyContainer.over(canvas)),
        "onCalm/calm" to (c.onCalmContainer to c.calmContainer),
    )

    private fun Color.over(base: Color) = Color(
        red = red * alpha + base.red * (1 - alpha),
        green = green * alpha + base.green * (1 - alpha),
        blue = blue * alpha + base.blue * (1 - alpha),
    )

    private fun assertAa(pairs: Map<String, Pair<Color, Color>>, theme: String) {
        val failing = pairs.mapValues { (_, p) -> contrast(p.first, p.second) }.filterValues { it < AA }
        assertTrue("$theme sin contraste AA: $failing", failing.isEmpty())
    }

    @Test
    fun `tema claro cumple AA`() {
        assertAa(schemePairs(LightColors) + extraPairs(SentiaColors.Light, LightColors.background), "claro")
    }

    @Test
    fun `tema oscuro derivado cumple AA`() {
        assertAa(schemePairs(DarkColors) + extraPairs(SentiaColors.Dark, DarkColors.background), "oscuro")
    }

    @Test
    fun `el modo de tema se resuelve contra el sistema`() {
        assertEquals(true, ThemeMode.SYSTEM.isDark(systemIsDark = true))
        assertEquals(false, ThemeMode.SYSTEM.isDark(systemIsDark = false))
        assertEquals(false, ThemeMode.LIGHT.isDark(systemIsDark = true))
        assertEquals(true, ThemeMode.DARK.isDark(systemIsDark = false))
    }

    private companion object {
        const val AA = 4.5
    }
}
