package org.example.projects.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import org.example.projects.R

actual object LeafReadFonts {
    actual val titulos: FontFamily = familia(R.font.lora, FontWeight.SemiBold)
    actual val texto: FontFamily =
        familia(R.font.inter, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

    @OptIn(ExperimentalTextApi::class)
    private fun familia(recurso: Int, vararg pesos: FontWeight) = FontFamily(
        pesos.map { peso ->
            Font(recurso, peso, variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight)))
        }
    )
}
