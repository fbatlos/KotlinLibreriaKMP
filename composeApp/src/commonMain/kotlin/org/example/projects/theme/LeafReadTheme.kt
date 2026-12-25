package org.example.projects.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Colors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.MaterialTheme as Material2Theme
import androidx.compose.material.Shapes as Material2Shapes
import androidx.compose.material.Typography as Material2Typography

/** Distances between elements, so every screen breathes the same way. */
object Espacio {
    val xs = 4.dp
    val s = 8.dp
    val m = 16.dp
    val l = 24.dp
    val xl = 40.dp
}

private val Esquinas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

private fun TextStyle.titulo() = copy(fontFamily = LeafReadFonts.titulos, fontWeight = FontWeight.SemiBold)
private fun TextStyle.texto() = copy(fontFamily = LeafReadFonts.texto)

private val Letras = Typography().run {
    copy(
        displaySmall = displaySmall.titulo(),
        headlineLarge = headlineLarge.titulo(),
        headlineMedium = headlineMedium.titulo(),
        headlineSmall = headlineSmall.titulo(),
        titleLarge = titleLarge.titulo(),
        titleMedium = titleMedium.texto(),
        titleSmall = titleSmall.texto(),
        bodyLarge = bodyLarge.texto(),
        bodyMedium = bodyMedium.texto(),
        bodySmall = bodySmall.texto(),
        labelLarge = labelLarge.texto(),
        labelMedium = labelMedium.texto(),
        labelSmall = labelSmall.texto()
    )
}

private val LetrasMaterial2 = Material2Typography(defaultFontFamily = LeafReadFonts.texto).run {
    copy(h4 = h4.titulo(), h5 = h5.titulo(), h6 = h6.titulo())
}

private fun ColorScheme.toMaterial2(oscuro: Boolean) = Colors(
    primary = primary,
    primaryVariant = primaryContainer,
    secondary = tertiary,
    secondaryVariant = tertiaryContainer,
    background = background,
    surface = surface,
    error = error,
    onPrimary = onPrimary,
    onSecondary = onTertiary,
    onBackground = onBackground,
    onSurface = onSurface,
    onError = onError,
    isLight = !oscuro
)

/**
 * Applies the same look to Material 3 and to the screens still on Material 2.
 * Dark mode stays off until every screen takes its colors from the theme instead of AppColors.
 */
@Composable
fun LeafReadTheme(oscuro: Boolean = false, content: @Composable () -> Unit) {
    val colores = if (oscuro) LeafReadDarkColors else LeafReadLightColors
    MaterialTheme(colorScheme = colores, shapes = Esquinas, typography = Letras) {
        Material2Theme(
            colors = colores.toMaterial2(oscuro),
            typography = LetrasMaterial2,
            shapes = Material2Shapes(Esquinas.small, Esquinas.medium, Esquinas.large),
            content = content
        )
    }
}
