package org.example.projects.Screens

import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Valoracion

val NOTAS = 5 downTo 1
val LARGO_COMENTARIO = 4..1000

/** [porEstrellas] has an entry for every score, also those nobody gave. */
data class ResumenOpiniones(val media: Double, val total: Int, val porEstrellas: Map<Int, Int>)

enum class OrdenOpiniones(val texto: String) {
    RECIENTES("Más recientes"),
    MEJOR("Mejor nota"),
    PEOR("Peor nota")
}

enum class PermisoOpinar { SIN_SESION, COMPROBANDO, SIN_COMPRAR, PUEDE, YA_OPINO }

fun resumir(opiniones: List<Valoracion>): ResumenOpiniones? {
    if (opiniones.isEmpty()) return null
    return ResumenOpiniones(
        media = opiniones.map { it.valoracion }.average(),
        total = opiniones.size,
        porEstrellas = NOTAS.associateWith { nota -> opiniones.count { it.valoracion == nota } }
    )
}

fun ordenar(opiniones: List<Valoracion>, orden: OrdenOpiniones): List<Valoracion> {
    val recientes = opiniones.sortedByDescending { it.fecha }
    return when (orden) {
        OrdenOpiniones.RECIENTES -> recientes
        OrdenOpiniones.MEJOR -> recientes.sortedByDescending { it.valoracion }
        OrdenOpiniones.PEOR -> recientes.sortedBy { it.valoracion }
    }
}

/**
 * [compras] is null until the orders are loaded. If they cannot be loaded the form is shown anyway,
 * because the server checks the purchase too.
 */
fun permisoOpinar(
    usuario: String?,
    libroId: String?,
    opiniones: List<Valoracion>,
    compras: List<Compra>?,
    falloCompras: Boolean
): PermisoOpinar = when {
    usuario == null -> PermisoOpinar.SIN_SESION
    opiniones.any { it.usuarioName == usuario } -> PermisoOpinar.YA_OPINO
    compras == null -> if (falloCompras) PermisoOpinar.PUEDE else PermisoOpinar.COMPROBANDO
    compras.any { compra -> compra.items.any { it.libro._id == libroId } } -> PermisoOpinar.PUEDE
    else -> PermisoOpinar.SIN_COMPRAR
}
