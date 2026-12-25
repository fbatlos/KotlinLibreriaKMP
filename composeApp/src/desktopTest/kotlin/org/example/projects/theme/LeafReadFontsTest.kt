package org.example.projects.theme

import org.jetbrains.skia.Font
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LeafReadFontsTest {
    private fun ancho(peso: Int) = Font(cargarFuente("lora", peso), 40f).measureTextWidth("Recomendaciones")

    @Test
    fun lasLetrasVanDentroDeLaApp() {
        assertEquals("Lora", cargarFuente("lora", 600).familyName)
        assertEquals("Inter", cargarFuente("inter", 400).familyName)
    }

    @Test
    fun elGrosorPedidoSeAplica() = assertTrue(ancho(600) > ancho(400), "${ancho(600)} y ${ancho(400)}")
}
