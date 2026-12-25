package org.example.projects.theme

import org.example.projects.BaseDeDatos.model.Stock
import org.example.projects.BaseDeDatos.model.TipoStock
import java.util.Locale

private val ES = Locale("es", "ES")
private const val NBSP = '\u00A0'

fun formatPrecio(precio: Double?, moneda: String? = "EUR"): String {
    if (precio == null) return "Precio no disponible"
    val simbolo = if (moneda == null || moneda.equals("EUR", ignoreCase = true)) "€" else moneda.uppercase()
    return "%.2f".format(ES, precio) + NBSP + simbolo
}

/** Null when nobody has rated the book: a zero would look like a bad score. */
fun formatValoracion(media: Double?): String? =
    if (media == null || media <= 0.0) null else "★ " + "%.1f".format(ES, media)

private const val POCAS_UNIDADES = 3

fun textoStock(stock: Stock): String = when (stock.tipo) {
    TipoStock.AGOTADO -> "Agotado"
    TipoStock.PREVENTA -> "Preventa"
    TipoStock.DISPONIBLE -> when (stock.numero) {
        1 -> "Última unidad"
        in 2..POCAS_UNIDADES -> "Últimas ${stock.numero} unidades"
        else -> "En stock"
    }
}
