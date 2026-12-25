package org.example.projects

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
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
import org.example.projects.BaseDeDatos.model.Libro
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

/** A small fake server: the average of the book changes only once the review has been changed. */
@OptIn(ExperimentalCoroutinesApi::class)
class ResenasTest {
    private var media = 5.0
    private var falla = false
    private var enviado = ""
    private val resena get() = """{"_id":"r1","libroid":"l1","usuarioName":"ana","valoracion":${media.toInt()},"comentario":"Bien","fecha":"2026-12-01T10:00:00"}"""
    private val libro get() = """{"_id":"l1","titulo":"Libro","autores":[],"categorias":[],"valoracionMedia":$media,"stock":{"tipo":"DISPONIBLE","numero":3}}"""
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    private val api = APIServiceImpl(HttpClient(MockEngine { peticion ->
        val cabeceras = headersOf(HttpHeaders.ContentType, "application/json")
        when {
            peticion.method == HttpMethod.Get && peticion.url.encodedPath == "/libros" -> respond("[$libro]", HttpStatusCode.OK, cabeceras)
            peticion.method == HttpMethod.Get -> respond("[$resena]", HttpStatusCode.OK, cabeceras)
            falla -> respond("""{"message":"No se puede","uri":"/"}""", HttpStatusCode.BadRequest, cabeceras)
            peticion.method == HttpMethod.Put -> {
                enviado = peticion.url.encodedPath + " " + peticion.body.toByteArray().decodeToString()
                media = 2.0
                respond(resena, HttpStatusCode.OK, cabeceras)
            }
            else -> {
                media = 0.0
                respond("", HttpStatusCode.NoContent, cabeceras)
            }
        }
    }) {
        install(ContentNegotiation) { json(json) }
        defaultRequest { url("http://localhost/") }
    })
    private val ui = UiStateViewModel()
    private val sesion = SharedViewModel()
    private val libros by lazy {
        LibrosViewModel(ui, sesion, api).apply { putLibroSelected(json.decodeFromString<Libro>(libro)) }
    }

    @BeforeTest
    fun antes() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        sesion.setToken("t")
    }

    @AfterTest
    fun despues() = Dispatchers.resetMain()

    @Test
    fun alEditarSeEnviaElCambioYSeActualizaLaNotaDelLibroAbierto() = runTest(timeout = 5.seconds) {
        var guardada = false
        libros.editValoracion("r1", 2, "Peor") { guardada = true }

        assertEquals(2.0, libros.libroSelected.first { it?.valoracionMedia == 2.0 }?.valoracionMedia)
        assertTrue(guardada)
        assertEquals("""/valoracion/r1 {"valoracion":2,"comentario":"Peor"}""", enviado)
    }

    @Test
    fun siFallaLaEdicionSeAvisaYNoSeDaPorGuardada() = runTest(timeout = 5.seconds) {
        falla = true
        var guardada = false
        libros.editValoracion("r1", 2, "Peor") { guardada = true }

        ui.showDialog.first { it }
        assertFalse(guardada)
        assertTrue("No se puede" in ui.textError.value)
        ui.isLoading.first { !it }
    }

    @Test
    fun alBorrarSeRecargaElLibroDespuesDeBorrar() = runTest(timeout = 5.seconds) {
        libros.deleteMiValoracion("r1")

        assertEquals(0.0, libros.libros.first { it.isNotEmpty() }.single().valoracionMedia)
    }

    @Test
    fun elErrorAlBorrarNoHablaDeAnadir() = runTest(timeout = 5.seconds) {
        falla = true
        libros.deleteMiValoracion("r1")

        ui.showDialog.first { it }
        assertTrue("eliminar" in ui.textError.value)
    }
}
