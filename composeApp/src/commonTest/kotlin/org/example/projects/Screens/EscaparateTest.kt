package org.example.projects.Screens

import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.Stock
import org.example.projects.BaseDeDatos.model.TipoStock.AGOTADO
import org.example.projects.BaseDeDatos.model.TipoStock.DISPONIBLE
import org.example.projects.BaseDeDatos.model.TipoStock.PREVENTA
import org.example.projects.Screens.LibrosMostrar.FiltroCatalogo
import org.example.projects.ViewModel.InicioViewModel
import org.example.projects.theme.textoStock
import kotlin.test.Test
import kotlin.test.assertEquals

class EscaparateTest {
    private fun libro(titulo: String?, precio: Double = 10.0, categoria: String = "Novela", media: Double? = 0.0) =
        Libro(titulo, titulo, autores = listOf("Autora de $titulo"), precio = precio,
            categorias = mutableListOf(categoria), valoracionMedia = media, stock = Stock(DISPONIBLE, 9))

    private val dracula = libro("Drácula", 14.5, "Terror", 4.0)
    private val regenta = libro("La Regenta", 18.9, media = 4.8)
    private val rimas = libro("Rimas", 9.95, "Poesía")
    private val libros = listOf(dracula, regenta, rimas)

    @Test
    fun buscarFuncionaConLibrosSinIsbn() = assertEquals(listOf(regenta), FiltroCatalogo("regenta").aplicar(libros))

    @Test
    fun buscarFuncionaConLibrosSinTitulo() =
        assertEquals(listOf(rimas), FiltroCatalogo("rimas").aplicar(listOf(libro(null), rimas)))

    @Test
    fun losFiltrosSeCombinan() =
        assertEquals(listOf(dracula), FiltroCatalogo(categoria = "Terror", precioMin = 10.0, precioMax = 15.0).aplicar(libros))

    @Test
    fun elStockSeExplicaConPalabras() {
        assertEquals("En stock", textoStock(Stock(DISPONIBLE, 12)))
        assertEquals("Últimas 3 unidades", textoStock(Stock(DISPONIBLE, 3)))
        assertEquals("Última unidad", textoStock(Stock(DISPONIBLE, 1)))
        assertEquals("Agotado", textoStock(Stock(AGOTADO, 0)))
        assertEquals("Preventa", textoStock(Stock(PREVENTA, 0)))
    }

    @Test
    fun mejorValoradosSoloIncluyeLibrosConOpiniones() {
        val inicio = InicioViewModel()
        inicio.getLibrosMejorValorados(libros)
        assertEquals(listOf(regenta, dracula), inicio.librosMejorValorados.value)
    }
}
