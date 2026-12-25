package org.example.projects.Screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.AvisoServidor
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.componentes_login.CustomPasswordField
import org.example.projects.Screens.componentes_login.CustomTextField
import org.example.projects.Screens.componentes_login.PanelCuenta
import org.example.projects.ViewModel.*

//Pantalla de login
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    navController: Navegator,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    uiStateViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel
) {
    val usuario by authViewModel.username.collectAsState()
    val contrasenia by authViewModel.contrasenia.collectAsState()
    val puedeEntrar by authViewModel.isLoginEnable.collectAsState()
    val cargando by uiStateViewModel.isLoading.collectAsState()

    fun entrar() {
        if (!puedeEntrar || cargando) return
        authViewModel.fetchLogin(usuario.replace(" ", ""), contrasenia) { correcto ->
            if (correcto) {
                carritoViewModel.getCesta()
                authViewModel.fetchUsuario()
                authViewModel.fetchAllAvatares()
                sharedViewModel.comprobarAdmin()
                navController.navigateTo(AppRoutes.LibroLista)
            }
        }
    }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiStateViewModel, sharedViewModel) {
        PanelCuenta("Inicia sesión", "Guarda tus favoritos y sigue tus pedidos.") {
            CustomTextField(
                value = usuario,
                onValueChange = { authViewModel.onLogChange(it, contrasenia) },
                label = "Usuario",
                leadingIcon = Icons.Default.Person
            )
            CustomPasswordField(
                value = contrasenia,
                onValueChange = { authViewModel.onLogChange(usuario, it) },
                onListo = ::entrar
            )
            BotonPrincipal(
                texto = "Iniciar sesión",
                onClick = ::entrar,
                modifier = Modifier.fillMaxWidth().testTag("botonIniciarSesion"),
                enabled = puedeEntrar,
                cargando = cargando
            )
            AvisoServidor(cargando)
            TextButton(onClick = { navController.navigateTo(AppRoutes.Registro) }, modifier = Modifier.fillMaxWidth()) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}
