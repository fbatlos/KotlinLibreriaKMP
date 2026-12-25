package org.example.projects.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.Valoracion
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.AvisoServidor
import org.example.projects.Screens.CommonParts.EditarOpinion
import org.example.projects.Screens.CommonParts.EliminarOpinion
import org.example.projects.Screens.CommonParts.ErrorDeCarga
import org.example.projects.Screens.CommonParts.fechaOpinion
import org.example.projects.Screens.CommonParts.Estrellas
import org.example.projects.Screens.CommonParts.ListaConTitulo
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.CommonParts.PantallaMensaje
import org.example.projects.Screens.CommonParts.SiluetaTarjeta
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.Screens.LibrosMostrar.abrirLibro
import org.example.projects.ViewModel.*
import org.example.projects.ViewModel.EstadoCarga
import org.example.projects.theme.Espacio

//Pantalla de valoraciones para que el usuario pueda verlas y eliminarlas
@Composable
fun MisValoracionesScreen(
    navController: Navegator,
    librosViewModel: LibrosViewModel,
    uiViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel,
    carritoViewModel: CarritoViewModel,
    authViewModel: AuthViewModel
) {
    val valoraciones by librosViewModel.misValoraciones.collectAsState()
    val carga by librosViewModel.cargaMisValoraciones.estado.collectAsState()
    val libros by librosViewModel.libros.collectAsState()
    val cargando by uiViewModel.isLoading.collectAsState()
    var porEditar by remember { mutableStateOf<Valoracion?>(null) }
    var porEliminar by remember { mutableStateOf<Valoracion?>(null) }

    LaunchedEffect(Unit) { librosViewModel.getMisValoraciones() }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        val lista = valoraciones
        when {
            lista == null && carga == EstadoCarga.ERROR -> ErrorDeCarga(onReintentar = { librosViewModel.getMisValoraciones() })
            lista == null -> ListaConTitulo("Mis reseñas") {
                item { AvisoServidor(cargando = true) }
                items(3) { SiluetaTarjeta() }
            }
            lista.isEmpty() -> PantallaMensaje(
                titulo = "Todavía no has escrito reseñas",
                texto = "Abre un libro que hayas comprado y cuenta qué te pareció.",
                boton = "Ver el catálogo",
                onClick = { navController.navigateTo(AppRoutes.LibroLista) }
            )
            else -> ListaConTitulo("Mis reseñas") {
                items(lista) { valoracion ->
                    val libro = libros.find { it._id == valoracion.libroid }
                    TarjetaResena(
                        valoracion = valoracion,
                        libro = libro,
                        onLibro = { libro?.let { abrirLibro(it, librosViewModel, navController) } },
                        onEditar = { porEditar = valoracion },
                        onEliminar = { porEliminar = valoracion }
                    )
                }
            }
        }
    }

    porEditar?.let { valoracion ->
        EditarOpinion(valoracion, cargando, onCerrar = { porEditar = null }) { nota, comentario ->
            valoracion._id?.let { librosViewModel.editValoracion(it, nota, comentario) { porEditar = null } }
        }
    }
    porEliminar?.let { valoracion ->
        EliminarOpinion(onCerrar = { porEliminar = null }) {
            valoracion._id?.let { librosViewModel.deleteMiValoracion(it) }
            porEliminar = null
        }
    }
}

/** [libro] is null when the book is no longer in the catalog. */
@Composable
private fun TarjetaResena(
    valoracion: Valoracion,
    libro: Libro?,
    onLibro: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
            if (libro != null) PortadaLibro(libro, Modifier.width(72.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                Text(libro?.titulo ?: "Libro no disponible", style = MaterialTheme.typography.titleLarge)
                Estrellas(valoracion.valoracion)
                Text(
                    text = fechaOpinion(valoracion),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(valoracion.comentario, style = MaterialTheme.typography.bodyLarge)
                Row {
                    if (libro != null) TextButton(onClick = onLibro) { Text("Ver el libro") }
                    TextButton(onClick = onEditar) { Text("Editar") }
                    TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
