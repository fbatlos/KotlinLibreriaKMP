package org.example.projects

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.example.projects.BaseDeDatos.APIServiceImpl
import org.example.projects.ViewModel.AuthViewModel
import org.example.projects.ViewModel.Carga
import org.example.projects.ViewModel.CarritoViewModel
import org.example.projects.ViewModel.EstadoCarga
import org.example.projects.ViewModel.LibrosViewModel
import org.example.projects.ViewModel.SharedViewModel
import org.example.projects.ViewModel.UiStateViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class CargaTest {
    private var estadoHttp = HttpStatusCode.OK
    private var cuerpo = "[]"
    private val resena = """[{"_id":"1","libroid":"%s","usuarioName":"ana","valoracion":4,"comentario":"Bien","fecha":"2026-12-01T10:00:00"}]"""

    private val api = APIServiceImpl(HttpClient(MockEngine {
        val texto = if (estadoHttp == HttpStatusCode.OK) cuerpo else """{"message":"caído","uri":"/"}"""
        respond(texto, estadoHttp, headersOf(HttpHeaders.ContentType, "application/json"))
    }) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; explicitNulls = false }) }
        defaultRequest { url("http://localhost/") }
    })
    private val ui = UiStateViewModel()
    private val sesion = SharedViewModel()
    private val libros by lazy { LibrosViewModel(ui, sesion, api) }

    private suspend fun Carga.fin() = estado.first { it != EstadoCarga.CARGANDO }

    @BeforeTest
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun despues() = Dispatchers.resetMain()

    @Test
    fun siFallaLaPrimeraCargaSePuedeReintentar() = runTest(timeout = 5.seconds) {
        estadoHttp = HttpStatusCode.ServiceUnavailable
        libros.fetchLibros()
        assertEquals(EstadoCarga.ERROR, libros.cargaLibros.fin())
        assertFalse(ui.showDialog.value)

        estadoHttp = HttpStatusCode.OK
        libros.fetchLibros()
        assertEquals(EstadoCarga.LISTO, libros.cargaLibros.fin())
    }

    @Test
    fun unaListaVaciaNoEsUnError() = runTest(timeout = 5.seconds) {
        sesion.setToken("t")
        val carrito = CarritoViewModel(ui, AuthViewModel(ui, sesion), sesion, api)
        carrito.getTicketsCompra()
        assertEquals(EstadoCarga.LISTO, carrito.cargaPedidos.fin())
        assertEquals(emptyList(), carrito.tickets.value)
    }

    @Test
    fun siFallaAlActualizarSeConservanLosDatosYSeAvisa() = runTest(timeout = 5.seconds) {
        sesion.setToken("t")
        cuerpo = resena.format("a")
        libros.getMisValoraciones()
        libros.cargaMisValoraciones.fin()

        estadoHttp = HttpStatusCode.ServiceUnavailable
        libros.getMisValoraciones()
        assertEquals(EstadoCarga.ERROR, libros.cargaMisValoraciones.fin())
        assertEquals(1, libros.misValoraciones.value?.size)
        assertTrue(ui.showDialog.value)
    }

    @Test
    fun alCambiarDeLibroNoQuedanLasOpinionesDelAnterior() = runTest(timeout = 5.seconds) {
        cuerpo = resena.format("a")
        libros.fetchValoraciones("a")
        libros.cargaValoraciones.fin()

        estadoHttp = HttpStatusCode.ServiceUnavailable
        libros.fetchValoraciones("b")
        assertEquals(EstadoCarga.ERROR, libros.cargaValoraciones.fin())
        assertEquals(null, libros.valoraciones.value)
    }
}
