package org.example.projects.theme

import androidx.compose.ui.text.font.FontFamily

/** The only place that decides the fonts of the app: Lora for titles and Inter for the rest. */
expect object LeafReadFonts {
    val titulos: FontFamily
    val texto: FontFamily
}
