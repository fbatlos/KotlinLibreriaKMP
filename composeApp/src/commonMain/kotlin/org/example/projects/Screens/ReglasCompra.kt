package org.example.projects.Screens

import org.example.projects.BaseDeDatos.model.Compra

private const val GASTOS_ENVIO = 5.99
private const val ENVIO_GRATIS_DESDE = 50.0
private const val LONGITUD_MINIMA = 3
private val formatoEmail = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")

/** Shipping rules, the same ones the API applies in Stripe. */
fun gastosEnvio(subtotal: Double): Double =
    if (subtotal <= 0.0 || subtotal > ENVIO_GRATIS_DESDE) 0.0 else GASTOS_ENVIO

/** What was paid for the order, with the prices of that day and the shipping. */
fun totalPagado(compra: Compra): Double {
    val subtotal = compra.items.sumOf { (it.libro.precio ?: 0.0) * it.cantidad }
    return subtotal + gastosEnvio(subtotal)
}

/** First problem of the sign-up form, or null when it can be sent. */
fun errorRegistro(usuario: String, email: String, contrasenia: String, repetida: String): String? = when {
    usuario.isBlank() -> "Escribe un nombre de usuario"
    !formatoEmail.matches(email.trim()) -> "Escribe un correo válido"
    contrasenia.length < LONGITUD_MINIMA -> "La contraseña necesita al menos $LONGITUD_MINIMA caracteres"
    contrasenia != repetida -> "Las contraseñas no coinciden"
    else -> null
}
