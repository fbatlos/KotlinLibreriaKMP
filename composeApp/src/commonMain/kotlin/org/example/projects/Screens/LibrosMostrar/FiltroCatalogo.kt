package org.example.projects.Screens.LibrosMostrar

import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.TipoStock

data class FiltroCatalogo(
    val texto: String = "",
    val stock: TipoStock? = null,
    val categoria: String? = null,
    val precioMin: Double? = null,
    val precioMax: Double? = null
) {
    fun aplicar(libros: List<Libro>): List<Libro> = libros.filter { libro ->
        coincideTexto(libro) &&
            (stock == null || libro.stock.tipo == stock) &&
            (categoria == null || categoria in libro.categorias) &&
            (precioMin == null || (libro.precio ?: 0.0) >= precioMin) &&
            (precioMax == null || (libro.precio ?: 0.0) <= precioMax)
    }

    private fun coincideTexto(libro: Libro): Boolean =
        texto.isEmpty() || libro.titulo.orEmpty().contains(texto, ignoreCase = true) ||
            libro.autores.any { it.contains(texto, ignoreCase = true) } ||
            libro.categorias.any { it.contains(texto, ignoreCase = true) } ||
            libro.isbn13.orEmpty().contains(texto, ignoreCase = true)
}
