package org.example.projects.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FormatoTest {
    @Test
    fun precioConComaYDosDecimales() = assertEquals("18,90\u00A0€", formatPrecio(18.9, "EUR"))

    @Test
    fun otraMonedaConservaSuCodigo() = assertEquals("9,00\u00A0USD", formatPrecio(9.0, "USD"))

    @Test
    fun sinPrecioLoDiceConPalabras() = assertEquals("Precio no disponible", formatPrecio(null, "EUR"))

    @Test
    fun valoracionConUnDecimal() = assertEquals("★ 4,5", formatValoracion(4.5))

    @Test
    fun sinOpinionesNoHayValoracion() {
        assertNull(formatValoracion(0.0))
        assertNull(formatValoracion(null))
    }
}
