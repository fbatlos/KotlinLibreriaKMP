package org.example.projects

import com.es.aplicacion.dto.LibroDTO
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import org.example.projects.BaseDeDatos.APIServiceImpl
import org.example.projects.BaseDeDatos.ConfirmacionPago
import org.example.projects.BaseDeDatos.ErrorAPI.AuthException
import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Direccion
import org.example.projects.BaseDeDatos.model.ItemCompra
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConfirmacionPagoTest {
    private val compra = Compra(
        "ana", listOf(ItemCompra(LibroDTO("1", "Drácula", 14.5, "EUR"), 1)), "2026-12-25T10:00",
        Direccion("Mayor", "1", "Huelva", "Huelva")
    )
    private val llamadas = mutableListOf<String>()

    /** Fake LeafRead API with the same routes and methods as the real one. */
    private fun confirmacion(
        estados: List<String>,
        ticket: (Int) -> HttpStatusCode = { HttpStatusCode.OK },
        estadoHttp: HttpStatusCode = HttpStatusCode.OK,
        cesta: HttpStatusCode = HttpStatusCode.NoContent
    ): ConfirmacionPago {
        var consultas = 0
        var tickets = 0
        val json = headersOf(HttpHeaders.ContentType, "application/json")
        val error = """{"message":"error","uri":"/"}"""
        val engine = MockEngine { request ->
            val ruta = "${request.method.value} ${request.url.encodedPath}"
            llamadas += ruta
            when (ruta) {
                "GET /compra/estado/cs_1" ->
                    if (estadoHttp == HttpStatusCode.OK)
                        respond("""{"estatus":"${estados[minOf(consultas++, estados.lastIndex)]}"}""", estadoHttp, json)
                    else respond(error, estadoHttp, json)
                "POST /compra/ticket" -> {
                    val estado = ticket(tickets++)
                    respond(if (estado == HttpStatusCode.OK) """{"creado":true}""" else error, estado, json)
                }
                "DELETE /usuarios/cesta" ->
                    respond(if (cesta == HttpStatusCode.NoContent) "" else error, cesta, json)
                else -> respond(error, HttpStatusCode.MethodNotAllowed, json)
            }
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json() }
            defaultRequest { contentType(ContentType.Application.Json) }
        }
        return ConfirmacionPago(APIServiceImpl(client), intervaloMs = 10, intentos = 3)
    }

    @Test
    fun registraElPedidoCuandoStripeConfirmaYLuegoVaciaLaCesta() = runTest {
        assertTrue(confirmacion(listOf("unpaid", "paid")).esperar("cs_1", compra, "token"))
        assertEquals(
            listOf("GET /compra/estado/cs_1", "GET /compra/estado/cs_1", "POST /compra/ticket", "DELETE /usuarios/cesta"),
            llamadas
        )
    }

    @Test
    fun sinPagoNoRegistraElPedidoNiTocaLaCesta() = runTest {
        assertFalse(confirmacion(listOf("unpaid")).esperar("cs_1", compra, "token"))
        assertEquals(List(3) { "GET /compra/estado/cs_1" }, llamadas)
    }

    @Test
    fun siElRegistroFallaReintentaSinVaciarLaCestaAntes() = runTest {
        val falloUnaVez = { intento: Int -> if (intento == 0) HttpStatusCode.InternalServerError else HttpStatusCode.OK }
        assertTrue(confirmacion(listOf("paid"), ticket = falloUnaVez).esperar("cs_1", compra, "token"))
        assertEquals(2, llamadas.count { it == "POST /compra/ticket" })
        assertEquals("DELETE /usuarios/cesta", llamadas.last())
    }

    @Test
    fun unFalloAlVaciarLaCestaNoAnulaElPedido() = runTest {
        val api = confirmacion(listOf("paid"), cesta = HttpStatusCode.InternalServerError)
        assertTrue(api.esperar("cs_1", compra, "token"))
        assertEquals(1, llamadas.count { it == "POST /compra/ticket" })
    }

    @Test
    fun siCaducaLaSesionDejaDeConsultar() = runTest {
        val api = confirmacion(listOf("paid"), estadoHttp = HttpStatusCode.Unauthorized)
        assertFailsWith<AuthException> { api.esperar("cs_1", compra, "token") }
        assertEquals(1, llamadas.size)
    }
}
