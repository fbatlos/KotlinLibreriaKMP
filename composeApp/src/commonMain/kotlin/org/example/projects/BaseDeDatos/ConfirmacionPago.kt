package org.example.projects.BaseDeDatos

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.example.projects.BaseDeDatos.ErrorAPI.AuthException
import org.example.projects.BaseDeDatos.model.Compra

/** Asks the API for the payment result, since the browser cannot notify the desktop app. */
class ConfirmacionPago(
    private val api: APIService,
    private val intervaloMs: Long = 4_000,
    private val intentos: Int = 225
) {
    /** Returns true once the order is registered. Retrying is safe: the API registers each payment once. */
    suspend fun esperar(sessionId: String, compra: Compra, token: String): Boolean {
        repeat(intentos) {
            if (registrarSiEstaPagado(sessionId, compra, token)) {
                vaciarCesta(token)
                return true
            }
            delay(intervaloMs)
        }
        return false
    }

    private suspend fun registrarSiEstaPagado(sessionId: String, compra: Compra, token: String): Boolean =
        try {
            val pagado = api.obtenerEstadoPago(sessionId, token)["estatus"] == PAGADO
            if (pagado) api.addTicket(compra, token)
            pagado
        } catch (e: CancellationException) {
            throw e
        } catch (e: AuthException) {
            throw e
        } catch (e: Exception) {
            false
        }

    /** The order is already registered, so a failure here must not report the payment as failed. */
    private suspend fun vaciarCesta(token: String) {
        try {
            api.removeAllCesta(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("No se pudo vaciar la cesta: ${e.message}")
        }
    }

    private companion object {
        const val PAGADO = "paid"
    }
}
