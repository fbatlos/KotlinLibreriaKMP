package org.example.projects.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.es.aplicacion.dto.LibroDTO
import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Direccion
import org.example.projects.BaseDeDatos.model.ItemCompra
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.CommonParts.PantallaMensaje
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.Screens.DireccionFormulario.DialogosDireccion
import org.example.projects.Screens.DireccionFormulario.enUnaLinea
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.ViewModel.*
import org.example.projects.theme.Espacio
import org.example.projects.theme.formatPrecio
import java.time.LocalDateTime

//Pantalla donde está todo lo relacionado con la compra
@Composable
fun CarritoScreen(
    navController: Navegator,
    uiViewModel: UiStateViewModel,
    authViewModel: AuthViewModel,
    librosViewModel: LibrosViewModel,
    sharedViewModel: SharedViewModel,
    carritoViewModel: CarritoViewModel
) {
    val items by carritoViewModel.items.collectAsState()
    val total by carritoViewModel.total.collectAsState()
    val libros by librosViewModel.libros.collectAsState()
    val cargando by uiViewModel.isLoading.collectAsState()
    val estadoPago by carritoViewModel.estadoPago.collectAsState()
    val direccion by authViewModel.direccionSeleccionada.collectAsState()
    val token by sharedViewModel.token.collectAsState()

    var mostrarDirecciones by remember { mutableStateOf(false) }
    var porEliminar by remember { mutableStateOf<LibroDTO?>(null) }

    LaunchedEffect(token) {
        if (!token.isNullOrBlank()) authViewModel.fetchDirecciones()
    }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        when {
            estadoPago == EstadoPago.ESPERANDO -> PantallaMensaje(
                titulo = "Esperando el pago",
                texto = "Termina el pago en el navegador. El pedido se confirmará aquí solo.",
                boton = "Dejar de esperar",
                cargando = true,
                onClick = { carritoViewModel.cancelarEsperaPago() }
            )

            estadoPago == EstadoPago.CONFIRMADO && items.isEmpty() -> PantallaMensaje(
                titulo = "Pedido confirmado",
                texto = "Hemos recibido tu pago. Puedes consultarlo cuando quieras en Mis pedidos.",
                boton = "Ver mis pedidos",
                onClick = {
                    carritoViewModel.cerrarAvisoPago()
                    navController.navigateTo(AppRoutes.HistorialCompra)
                }
            )

            items.isEmpty() -> PantallaMensaje(
                titulo = "Tu cesta está vacía",
                texto = "Explora el catálogo y encuentra tu próxima lectura.",
                boton = "Ver el catálogo",
                onClick = { navController.navigateTo(AppRoutes.LibroLista) }
            )

            else -> Cesta(
                items = items,
                libros = libros,
                onCantidad = { libro, cantidad -> carritoViewModel.actualizarCantidad(libro, cantidad) },
                onEliminar = { porEliminar = it }
            ) { modifier ->
                ResumenCompra(
                    subtotal = total,
                    direccion = direccion,
                    conSesion = !token.isNullOrBlank(),
                    cargando = cargando,
                    onIniciarSesion = { navController.navigateTo(AppRoutes.Login) },
                    onDireccion = { mostrarDirecciones = true },
                    onPagar = { envio ->
                        carritoViewModel.checkout(
                            Compra(authViewModel.username.value, items, LocalDateTime.now().toString(), envio)
                        )
                    },
                    modifier = modifier
                )
            }
        }
    }

    if (mostrarDirecciones) DialogosDireccion(authViewModel, onCerrar = { mostrarDirecciones = false })

    porEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("¿Quitar este libro?") },
            text = { Text("«${libro.titulo}» dejará de estar en tu cesta.") },
            confirmButton = {
                TextButton(onClick = {
                    carritoViewModel.eliminarLibro(libro)
                    porEliminar = null
                }) { Text("Quitar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

/** The summary goes beside the books on wide windows and below them on phones. */
@Composable
private fun Cesta(
    items: List<ItemCompra>,
    libros: List<Libro>,
    onCantidad: (LibroDTO, Int) -> Unit,
    onEliminar: (LibroDTO) -> Unit,
    resumen: @Composable (Modifier) -> Unit
) {
    val lista: LazyListScope.() -> Unit = {
        item { Text("Tu cesta", style = MaterialTheme.typography.headlineMedium) }
        items(items) { (libro, cantidad) ->
            CarritoItem(
                libro = libro,
                detalles = libros.find { it._id == libro._id },
                cantidad = cantidad,
                onCantidad = { onCantidad(libro, it) },
                onEliminar = { onEliminar(libro) }
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 760.dp) {
            Row(Modifier.padding(horizontal = Espacio.l), horizontalArrangement = Arrangement.spacedBy(Espacio.l)) {
                LazyColumn(
                    modifier = Modifier.weight(1f).widthIn(max = 720.dp),
                    contentPadding = PaddingValues(vertical = Espacio.l),
                    verticalArrangement = Arrangement.spacedBy(Espacio.m),
                    content = lista
                )
                resumen(Modifier.padding(top = Espacio.l).width(340.dp))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(Espacio.m),
                verticalArrangement = Arrangement.spacedBy(Espacio.m)
            ) {
                lista()
                item { resumen(Modifier) }
            }
        }
    }
}

@Composable
private fun ResumenCompra(
    subtotal: Double,
    direccion: Direccion?,
    conSesion: Boolean,
    cargando: Boolean,
    onIniciarSesion: () -> Unit,
    onDireccion: () -> Unit,
    onPagar: (Direccion) -> Unit,
    modifier: Modifier
) {
    val envio = gastosEnvio(subtotal)
    Tarjeta(modifier) {
        Text("Resumen", style = MaterialTheme.typography.titleLarge)
        if (conSesion && direccion != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Enviar a", style = MaterialTheme.typography.labelLarge)
                    Text(direccion.enUnaLinea(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onDireccion) { Text("Cambiar") }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
            FilaImporte("Subtotal", formatPrecio(subtotal))
            FilaImporte("Envío", if (envio == 0.0) "Gratis" else formatPrecio(envio))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FilaImporte("Total", formatPrecio(subtotal + envio), MaterialTheme.typography.titleLarge)
        val ancho = Modifier.fillMaxWidth()
        when {
            !conSesion -> BotonPrincipal("Iniciar sesión para comprar", onIniciarSesion, ancho)
            direccion == null -> BotonPrincipal("Elegir dirección de envío", onDireccion, ancho, cargando = cargando)
            else -> BotonPrincipal("Pagar", { onPagar(direccion) }, ancho, cargando = cargando)
        }
    }
}

@Composable
private fun FilaImporte(texto: String, importe: String, estilo: TextStyle = MaterialTheme.typography.bodyLarge) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(texto, style = estilo)
        Text(importe, style = estilo, fontWeight = FontWeight.SemiBold)
    }
}

/** [detalles] is null when the book is no longer in the catalog. */
@Composable
private fun CarritoItem(
    libro: LibroDTO,
    detalles: Libro?,
    cantidad: Int,
    onCantidad: (Int) -> Unit,
    onEliminar: () -> Unit
) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.padding(Espacio.m), horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
            if (detalles != null) PortadaLibro(detalles, Modifier.width(80.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                    Text(
                        text = libro.titulo.orEmpty().replace("+", " "),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatPrecio(libro.precio?.times(cantidad), libro.moneda),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = detalles?.autores.orEmpty().joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SelectorDeCantidad(cantidad, onCantidad)
                    TextButton(onClick = onEliminar) { Text("Quitar") }
                }
            }
        }
    }
}

//Aumenta o decrementa la contidad de libros en la cesta
@Composable
private fun SelectorDeCantidad(cantidad: Int, onCantidad: (Int) -> Unit) {
    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BotonCantidad("−", "Quitar una unidad", enabled = cantidad > 1) { onCantidad(cantidad - 1) }
            Text("$cantidad", Modifier.widthIn(min = 24.dp), textAlign = TextAlign.Center)
            BotonCantidad("+", "Añadir una unidad") { onCantidad(cantidad + 1) }
        }
    }
}

@Composable
private fun BotonCantidad(signo: String, descripcion: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(40.dp).semantics { contentDescription = descripcion }, enabled) {
        Text(signo, style = MaterialTheme.typography.titleMedium)
    }
}
