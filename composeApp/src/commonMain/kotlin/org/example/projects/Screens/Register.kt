package org.example.projects.Screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.AvisoServidor
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.componentes_login.CustomPasswordField
import org.example.projects.Screens.componentes_login.CustomTextField
import org.example.projects.Screens.componentes_login.PanelCuenta
import org.example.projects.ViewModel.*

//Pantalla de formulario para registrar un usuario
@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    navController: Navegator,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    uiViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel
) {
    val usuario by authViewModel.username.collectAsState()
    val contrasenia by authViewModel.contrasenia.collectAsState()
    val email by authViewModel.email.collectAsState()
    val cargando by uiViewModel.isLoading.collectAsState()

    var repetida by remember { mutableStateOf("") }
    // Problems are shown only after the first try, not while the person is typing
    var intentado by remember { mutableStateOf(false) }
    val problema = errorRegistro(usuario, email, contrasenia, repetida)

    fun registrar() {
        intentado = true
        if (problema != null || cargando) return
        authViewModel.fetchRegister(usuario.replace(" ", ""), email.trim(), contrasenia, repetida) { correcto ->
            if (correcto) {
                authViewModel.fetchUsuario()
                authViewModel.fetchAllAvatares()
                navController.navigateTo(AppRoutes.LibroLista)
            }
        }
    }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        PanelCuenta("Crea tu cuenta", "Solo necesitas un usuario y un correo.") {
            CustomTextField(
                value = usuario,
                onValueChange = { authViewModel.onRegisterChange(it, contrasenia, email) },
                label = "Usuario",
                leadingIcon = Icons.Default.Person
            )
            CustomTextField(
                value = email,
                onValueChange = { authViewModel.onRegisterChange(usuario, contrasenia, it) },
                label = "Correo electrónico",
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )
            CustomPasswordField(
                value = contrasenia,
                onValueChange = { authViewModel.onRegisterChange(usuario, it, email) }
            )
            CustomPasswordField(
                value = repetida,
                onValueChange = { repetida = it },
                label = "Repite la contraseña",
                puedeVerse = false,
                onListo = ::registrar
            )
            if (intentado && problema != null) Text(problema, color = MaterialTheme.colorScheme.error)
            BotonPrincipal("Crear cuenta", ::registrar, Modifier.fillMaxWidth(), cargando = cargando)
            AvisoServidor(cargando)
            TextButton(onClick = { navController.navigateTo(AppRoutes.Login) }, modifier = Modifier.fillMaxWidth()) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }
        }
    }
}
