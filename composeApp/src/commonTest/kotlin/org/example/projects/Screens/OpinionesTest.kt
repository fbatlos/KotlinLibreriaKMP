package org.example.projects.Screens

import com.es.aplicacion.dto.LibroDTO
import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Direccion
import org.example.projects.BaseDeDatos.model.ItemCompra
import org.example.projects.BaseDeDatos.model.Valoracion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OpinionesTest {
    private fun opinion(nota: Int, dia: Int, usuario: String = "u$dia") =
        Valoracion("$dia", "l1", usuario, nota, "Texto", "2026-12-%02dT10:00:00".format(dia))

    private fun compra(libro: String) =
        Compra("ana", listOf(ItemCompra(LibroDTO(libro, "Libro", 9.0, "EUR"), 1)), "2026-12-01T10:00:00", Direccion("C", "1", "H", "H"))

    private fun permiso(
        usuario: String? = "ana",
        opiniones: List<Valoracion> = emptyList(),
        compras: List<Compra>? = emptyList(),
        fallo: Boolean = false
    ) = permisoOpinar(usuario, "l1", opiniones, compras, fallo)

    @Test
    fun elResumenCuentaCadaEstrella() {
        val resumen = resumir(listOf(opinion(5, 1), opinion(5, 2), opinion(2, 3)))
        assertEquals(ResumenOpiniones(4.0, 3, mapOf(5 to 2, 4 to 0, 3 to 0, 2 to 1, 1 to 0)), resumen)
    }

    @Test
    fun sinOpinionesNoHayResumen() = assertNull(resumir(emptyList()))

    @Test
    fun aIgualNotaVaPrimeroLaMasReciente() {
        val lista = listOf(opinion(3, 1), opinion(5, 2), opinion(5, 4), opinion(1, 3))
        fun dias(orden: OrdenOpiniones) = ordenar(lista, orden).map { it._id }
        assertEquals(listOf<String?>("4", "3", "2", "1"), dias(OrdenOpiniones.RECIENTES))
        assertEquals(listOf<String?>("4", "2", "1", "3"), dias(OrdenOpiniones.MEJOR))
        assertEquals(listOf<String?>("3", "1", "4", "2"), dias(OrdenOpiniones.PEOR))
    }

    @Test
    fun soloOpinaQuienHaCompradoElLibro() {
        assertEquals(PermisoOpinar.SIN_SESION, permiso(usuario = null))
        assertEquals(PermisoOpinar.SIN_COMPRAR, permiso(compras = listOf(compra("otro"))))
        assertEquals(PermisoOpinar.PUEDE, permiso(compras = listOf(compra("otro"), compra("l1"))))
        assertEquals(PermisoOpinar.YA_OPINO, permiso(opiniones = listOf(opinion(4, 1, "ana")), compras = listOf(compra("l1"))))
    }

    @Test
    fun mientrasNoSeConocenLasComprasNoSeAfirmaNada() {
        assertEquals(PermisoOpinar.COMPROBANDO, permiso(compras = null))
        assertEquals(PermisoOpinar.PUEDE, permiso(compras = null, fallo = true))
    }
}
