package org.example.projects.theme

import AppColors
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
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
        comprobar("tertiary sobre fondo", c.tertiary, c.background)
    }

    @Test
    fun temaClaroSeLee() = comprobar(LeafReadLightColors)

    @Test
    fun temaOscuroSeLee() = comprobar(LeafReadDarkColors)

    @Test
    fun lasPantallasSinMigrarUsanLosColoresDelTema() {
        assertEquals(LeafReadLightColors.primary, AppColors.primary)
        assertEquals(LeafReadLightColors.background, AppColors.silver)
        assertEquals(LeafReadLightColors.error, AppColors.error)
    }

    @Test
    fun elBotonDeInicioDeSesionSeLee() = comprobar("primary sobre warning", AppColors.primary, AppColors.warning)
}
