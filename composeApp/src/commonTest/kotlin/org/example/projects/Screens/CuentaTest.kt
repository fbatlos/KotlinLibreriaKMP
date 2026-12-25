package org.example.projects.Screens

import com.es.aplicacion.dto.LibroDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Direccion
import org.example.projects.BaseDeDatos.model.ItemCompra
import org.example.projects.ViewModel.AuthViewModel
import org.example.projects.ViewModel.SharedViewModel
import org.example.projects.ViewModel.UiStateViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaTest {
    private val casa = Direccion("Mayor", "1", "Huelva", "Huelva")

    @BeforeTest
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun despues() = Dispatchers.resetMain()

    @Test
    fun alCerrarSesionNoQuedaLaDireccionDelUsuario() {
        val auth = AuthViewModel(UiStateViewModel(), SharedViewModel())
        auth.onLogChange("ana", "secreta")
        auth.seleccionarDireccion(casa)

        auth.logout()

        assertNull(auth.direccionSeleccionada.value)
        assertFalse(auth.isLoginEnable.value)
    }

    @Test
    fun alCerrarSesionSeOcultaElMenuDeAdministrador() {
        val sesion = SharedViewModel()
        sesion.isAdmin.value = true

        sesion.limpiar()

        assertFalse(sesion.isAdmin.value)
    }

    @Test
    fun elEnvioEsGratisAPartirDe50Euros() {
        assertEquals(5.99, gastosEnvio(24.95))
        assertEquals(5.99, gastosEnvio(50.0))
        assertEquals(0.0, gastosEnvio(50.01))
        assertEquals(0.0, gastosEnvio(0.0))
    }

    @Test
    fun elPedidoMuestraLoQueSePagoConElEnvio() {
        val drácula = ItemCompra(LibroDTO("1", "Drácula", 14.5, "EUR"), 2)
        assertEquals(34.99, totalPagado(Compra("ana", listOf(drácula), "2026-12-25T10:00:00", casa)), 0.001)
    }

    @Test
    fun elRegistroAvisaDelPrimerProblema() {
        assertEquals("Escribe un nombre de usuario", errorRegistro("", "a@b.es", "secreta", "secreta"))
        assertEquals("Escribe un correo válido", errorRegistro("ana", "ana", "secreta", "secreta"))
        assertEquals("La contraseña necesita al menos 3 caracteres", errorRegistro("ana", "a@b.es", "ab", "ab"))
        assertEquals("Las contraseñas no coinciden", errorRegistro("ana", "a@b.es", "secreta", "otra"))
        assertNull(errorRegistro("ana", "a@b.es", "secreta", "secreta"))
    }
}
