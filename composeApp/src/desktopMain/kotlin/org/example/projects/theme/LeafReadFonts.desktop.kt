package org.example.projects.theme

import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.skia.Data
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontVariation
import org.jetbrains.skia.Typeface
import androidx.compose.ui.text.platform.Typeface as ComposeTypeface

actual object LeafReadFonts {
    actual val titulos: FontFamily = FontFamily(ComposeTypeface(cargarFuente("lora", 600)))
    actual val texto: FontFamily = FontFamily(ComposeTypeface(cargarFuente("inter", 400)))
}

/** Compose 1.7 cannot pick a weight inside a variable font on desktop, so Skia fixes it here. */
internal fun cargarFuente(nombre: String, peso: Int): Typeface {
    val ruta = "/font/$nombre.ttf"
    val bytes = checkNotNull(LeafReadFonts::class.java.getResourceAsStream(ruta)) { "Falta la fuente $ruta" }
        .use { it.readBytes() }
    return checkNotNull(FontMgr.default.makeFromData(Data.makeFromBytes(bytes))) { "Fuente no válida: $ruta" }
        .makeClone(FontVariation("wght", peso.toFloat()))
}
