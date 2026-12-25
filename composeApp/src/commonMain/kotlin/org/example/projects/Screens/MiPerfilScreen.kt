package org.example.projects.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.example.projects.BaseDeDatos.model.Avatar
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.ListaConTitulo
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.Screens.DireccionFormulario.DialogosDireccion
import org.example.projects.ViewModel.*
import org.example.projects.theme.Espacio

//Mapea la imagen obtenia a un MapaDeBits
expect fun convertByteArrayToImageBitmap(byteArray: ByteArray): ImageBitmap

//Pantalla de mi perfil sonde puedes cambiar direcciones o el avatar y cerrar sesión
@Composable
fun MiPerfilScreen(
    librosViewModel: LibrosViewModel,
    navController: Navegator,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    uiViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel
) {
    val usuario by authViewModel.username.collectAsState()
    val email by authViewModel.email.collectAsState()
    val imagen by authViewModel.imagenUsuario.collectAsState()
    val avatares by authViewModel.listaAvatares.collectAsState()

    var mostrarAvatares by remember { mutableStateOf(false) }
    var mostrarDirecciones by remember { mutableStateOf(false) }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        ListaConTitulo("Mi perfil") {
            item {
                Tarjeta {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Espacio.l)
                    ) {
                        AvatarUsuario(usuario, imagen)
                        Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                            Text(usuario, style = MaterialTheme.typography.titleLarge)
                            Text(email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                    Column {
                        FilaOpcion("Cambiar avatar") { mostrarAvatares = true }
                        FilaOpcion("Direcciones de envío") { mostrarDirecciones = true }
                        FilaOpcion("Mis pedidos") { navController.navigateTo(AppRoutes.HistorialCompra) }
                        FilaOpcion("Mis reseñas", separador = false) { navController.navigateTo(AppRoutes.MisValoraciones) }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = {
                        authViewModel.logout()
                        librosViewModel.limpiar()
                        carritoViewModel.limpiar()
                        sharedViewModel.limpiar()
                        navController.navigateTo(AppRoutes.Login)
                    },
                    shape = MaterialTheme.shapes.medium
                ) { Text("Cerrar sesión", color = MaterialTheme.colorScheme.error) }
            }
        }
    }

    if (mostrarAvatares) {
        DialogoAvatares(
            avatares = avatares,
            onElegir = {
                authViewModel.cambiarAvatar(it)
                mostrarAvatares = false
            },
            onCerrar = { mostrarAvatares = false }
        )
    }
    if (mostrarDirecciones) DialogosDireccion(authViewModel, onCerrar = { mostrarDirecciones = false })
}

/** Shows the first letter of the name while there is no picture. */
@Composable
private fun AvatarUsuario(usuario: String, imagen: ImageBitmap?) {
    Surface(Modifier.size(88.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            if (imagen != null) {
                Image(imagen, contentDescription = "Tu avatar", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text(usuario.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge)
            }
        }
    }
}

@Composable
private fun FilaOpcion(texto: String, separador: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(Espacio.l, Espacio.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(texto, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
    if (separador) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

//Seleccionar el avatar
@Composable
private fun DialogoAvatares(avatares: List<Avatar>, onElegir: (String) -> Unit, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Elige tu avatar") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.height(320.dp),
                horizontalArrangement = Arrangement.spacedBy(Espacio.m),
                verticalArrangement = Arrangement.spacedBy(Espacio.m)
            ) {
                items(avatares) { avatar ->
                    val imagen = remember(avatar.data) { convertByteArrayToImageBitmap(avatar.data.toByteArray()) }
                    Image(
                        bitmap = imagen,
                        contentDescription = "Avatar ${avatar.filename}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape)
                            .clickable { avatar.id?.let(onElegir) }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
