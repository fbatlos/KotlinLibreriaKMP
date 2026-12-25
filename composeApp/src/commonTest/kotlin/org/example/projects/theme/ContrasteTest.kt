package org.example.projects.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

/** WCAG AA asks for at least 4.5:1 between text and its background. */
class ContrasteTest {
    private fun contraste(a: Color, b: Color): Float {
        val (claro, oscuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (claro + 0.05f) / (oscuro + 0.05f)
    }

    private fun comprobar(nombre: String, texto: Color, fondo: Color) {
        val valor = contraste(texto, fondo)
        assertTrue(valor >= 4.5f, "$nombre: $valor")
    }

    private fun comprobar(c: ColorScheme) {
        comprobar("onBackground", c.onBackground, c.background)
        comprobar("onSurface", c.onSurface, c.surface)
        comprobar("onSurfaceVariant", c.onSurfaceVariant, c.surfaceVariant)
        comprobar("onPrimary", c.onPrimary, c.primary)
        comprobar("onTertiary", c.onTertiary, c.tertiary)
        comprobar("onError", c.onError, c.error)
        comprobar("primary sobre fondo", c.primary, c.background)
        comprobar("onPrimaryContainer", c.onPrimaryContainer, c.primaryContainer)
        comprobar("primary sobre tarjeta", c.primary, c.surface)
        comprobar("error sobre fondo", c.error, c.background)
        comprobar("error sobre tarjeta", c.error, c.surface)
        comprobar("tertiary sobre tarjeta", c.tertiary, c.surface)
        comprobar("tarjeta sobre primary", c.surface, c.primary)
        comprobar("onSurfaceVariant sobre fondo", c.onSurfaceVariant, c.background)
        comprobar("tertiary sobre fondo", c.tertiary, c.background)
    }

    @Test
    fun temaClaroSeLee() = comprobar(LeafReadLightColors)

    @Test
    fun temaOscuroSeLee() = comprobar(LeafReadDarkColors)
}
