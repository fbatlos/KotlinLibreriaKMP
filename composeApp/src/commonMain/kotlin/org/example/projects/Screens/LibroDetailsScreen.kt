package org.example.projects.Screens

import org.example.projects.Screens.CommonParts.fechaOpinion
import org.example.projects.Screens.CommonParts.ResumenEstrellas
import org.example.projects.Screens.CommonParts.FormularioOpinion
import org.example.projects.Screens.CommonParts.EliminarOpinion
import org.example.projects.Screens.CommonParts.EditarOpinion
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.actapp.componentes_login.ErrorDialog
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.TipoStock
import org.example.projects.BaseDeDatos.model.Valoracion
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.Estrellas
import org.example.projects.Screens.CommonParts.HeaderConHamburguesa
import org.example.projects.Screens.CommonParts.LayoutPrincipal
import org.example.projects.Screens.CommonParts.MenuBurger
import org.example.projects.Screens.CommonParts.SiluetaTarjeta
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.Screens.LibrosMostrar.BotonFavorito
import org.example.projects.Screens.LibrosMostrar.EstadoStock
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.Screens.LibrosMostrar.abrirLibro
import org.example.projects.Screens.LibrosMostrar.cambiarFavorito
import org.example.projects.Utils.Utils
import org.example.projects.ViewModel.*
import org.example.projects.ViewModel.EstadoCarga
import org.example.projects.theme.Espacio
import org.example.projects.theme.formatPrecio
import org.example.projects.theme.formatValoracion
//Como mostrar una imagen en cada máquina
@Composable
expect fun ImagenLibroDetails(url: String?, contentDescription: String?, modifier: Modifier)
//Pantalla con los detalles de un libro
@Composable
fun LibroDetailScreen(
    navController: Navegator,
    authViewModel: AuthViewModel,
    librosViewModel: LibrosViewModel,
    carritoViewModel: CarritoViewModel,
    sharedViewModel: SharedViewModel,
    uiViewModel: UiStateViewModel
) {
    val librosSugeridos by librosViewModel.librosSugeridosCategorias.collectAsState()
    val librosSelected by librosViewModel.libroSelected.collectAsState()

    val isLoading by uiViewModel.isLoading.collectAsState()
    val showDialog by uiViewModel.showDialog.collectAsState()
    val textError by uiViewModel.textError.collectAsState()

    val favoritos by librosViewModel.librosFavoritos.collectAsState()
    val token by sharedViewModel.token.collectAsState()

    LaunchedEffect(librosSelected?.categorias) {
        librosSelected?.categorias?.firstOrNull()?.let { categoria ->
            librosViewModel.getLibrosByCategorias(categoria.replace("³", "").replace("+", " "))
        }
    }

    LayoutPrincipal(
        headerContent = { drawerState, scope ->
            HeaderConHamburguesa(
                onMenuClick = { scope.launch { drawerState.open() } },
                onSearch = {},
                onSearchClick = {},
                authViewModel = authViewModel,
                navController = navController,
                carritoViewModel = carritoViewModel
            )
        },
        drawerContent = { drawerState ->
            MenuBurger(drawerState, navController, uiViewModel, authViewModel, sharedViewModel)
        }
    ) { paddingValues ->
        val libro = librosSelected ?: return@LayoutPrincipal
        val id = libro._id
        val sugeridos = remember(librosSugeridos, id) { librosSugeridos.filter { it._id != id }.shuffled().take(8) }
        val scroll = rememberScrollState()

        LaunchedEffect(id) {
            scroll.scrollTo(0)
            id?.let { librosViewModel.fetchValoraciones(it) }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(scroll)
                .padding(vertical = Espacio.l),
            verticalArrangement = Arrangement.spacedBy(Espacio.xl)
        ) {
            FichaLibro(
                libro = libro,
                esFavorito = id in favoritos,
                onFavorito = if (token == null || id == null) null
                else { add -> cambiarFavorito(add, librosViewModel, id) },
                onCesta = { carritoViewModel.agregarLibro(Utils.castearLibroToLibroDTO(libro)) }
            )
            SeccionLibros("También te puede gustar", sugeridos) {
                abrirLibro(it, librosViewModel, navController)
            }
            Opiniones(
                libro = libro,
                cargando = isLoading,
                librosViewModel = librosViewModel,
                authViewModel = authViewModel,
                carritoViewModel = carritoViewModel,
                sharedViewModel = sharedViewModel
            )
        }

        if (showDialog) {
            ErrorDialog(textError = textError) { uiViewModel.setShowDialog(it) }
        }
    }
}

/** Cover beside the details on wide windows, above them on phones. */
@Composable
private fun FichaLibro(
    libro: Libro,
    esFavorito: Boolean,
    onFavorito: ((Boolean) -> Unit)?,
    onCesta: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Espacio.l)) {
        if (maxWidth >= 600.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xl)) {
                PortadaLibro(libro, Modifier.width(260.dp))
                DatosLibro(libro, esFavorito, onFavorito, onCesta, Modifier.weight(1f))
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Espacio.l)
            ) {
                PortadaLibro(libro, Modifier.width(200.dp))
                DatosLibro(libro, esFavorito, onFavorito, onCesta, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DatosLibro(
    libro: Libro,
    esFavorito: Boolean,
    onFavorito: ((Boolean) -> Unit)?,
    onCesta: () -> Unit,
    modifier: Modifier
) {
    val gris = MaterialTheme.colorScheme.onSurfaceVariant
    var pulsaciones by remember(libro._id) { mutableStateOf(0) }
    var anadido by remember(libro._id) { mutableStateOf(false) }
    LaunchedEffect(libro._id, pulsaciones) {
        if (pulsaciones > 0) {
            anadido = true
            delay(1_500)
            anadido = false
        }
    }
    Column(modifier.widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
        Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
            Text(libro.titulo?.replace("+", " ") ?: "Sin título", style = MaterialTheme.typography.headlineLarge)
            Text(libro.autores.joinToString(", ").replace("+", " "), style = MaterialTheme.typography.titleMedium, color = gris)
            Text(libro.categorias.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = gris)
        }
        Text(
            text = formatValoracion(libro.valoracionMedia) ?: "Sin opiniones todavía",
            style = MaterialTheme.typography.titleMedium,
            color = if (formatValoracion(libro.valoracionMedia) == null) gris else MaterialTheme.colorScheme.tertiary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.m)
        ) {
            Text(formatPrecio(libro.precio, libro.moneda), style = MaterialTheme.typography.headlineMedium)
            EstadoStock(libro)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.s)
        ) {
            BotonPrincipal(
                texto = if (anadido) "Añadido a la cesta" else "Añadir a la cesta",
                onClick = {
                    onCesta()
                    pulsaciones++
                },
                modifier = Modifier.weight(1f, fill = false).widthIn(max = 320.dp).fillMaxWidth(),
                enabled = libro.stock.tipo != TipoStock.AGOTADO
            )
            if (onFavorito != null) BotonFavorito(esFavorito, onFavorito)
        }
        Text(
            text = libro.descripcion?.replace("+", " ") ?: "No hay descripción disponible",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = Espacio.s)
        )
    }
}
/** Summary, form for buyers and reviews of the book. */
@Composable
private fun Opiniones(
    libro: Libro,
    cargando: Boolean,
    librosViewModel: LibrosViewModel,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    sharedViewModel: SharedViewModel
) {
    val valoraciones by librosViewModel.valoraciones.collectAsState()
    val carga by librosViewModel.cargaValoraciones.estado.collectAsState()
    val usuario by authViewModel.username.collectAsState()
    val token by sharedViewModel.token.collectAsState()
    val compras by carritoViewModel.tickets.collectAsState()
    val cargaCompras by carritoViewModel.cargaPedidos.estado.collectAsState()
    var orden by remember { mutableStateOf(OrdenOpiniones.RECIENTES) }
    var porEditar by remember { mutableStateOf<Valoracion?>(null) }
    var porEliminar by remember { mutableStateOf<Valoracion?>(null) }

    LaunchedEffect(token, libro._id) { if (token != null) carritoViewModel.getTicketsCompra() }

    val lista = valoraciones.orEmpty().filter { it.libroid == libro._id }
    val sesion = usuario.takeIf { token != null }

    Column(
        modifier = Modifier.padding(horizontal = Espacio.l).widthIn(max = 720.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Espacio.m)
    ) {
        Text("Opiniones", style = MaterialTheme.typography.titleLarge)
        if (valoraciones == null) {
            if (carga == EstadoCarga.ERROR) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("No hemos podido cargar las opiniones.")
                    TextButton(onClick = { libro._id?.let { librosViewModel.fetchValoraciones(it) } }) { Text("Reintentar") }
                }
            } else {
                SiluetaTarjeta()
            }
            return@Column
        }
        val resumen = resumir(lista)
        if (resumen != null) {
            ResumenEstrellas(resumen)
        } else {
            Text("Todavía no hay opiniones.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when (permisoOpinar(sesion, libro._id, lista, compras, cargaCompras == EstadoCarga.ERROR)) {
            PermisoOpinar.PUEDE -> FormularioOpinion(cargando) { puntuacion, comentario ->
                libro._id?.let {
                    librosViewModel.addValoracion(
                        Valoracion(null, it, usuario, puntuacion, comentario, LocalDateTime.now().toString())
                    )
                }
            }
            PermisoOpinar.SIN_COMPRAR -> AvisoOpinar("Podrás opinar cuando lo compres.")
            PermisoOpinar.SIN_SESION -> AvisoOpinar("Inicia sesión para opinar sobre los libros que hayas comprado.")
            PermisoOpinar.COMPROBANDO, PermisoOpinar.YA_OPINO -> Unit
        }
        if (lista.size > 1) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Espacio.s)
            ) {
                OrdenOpiniones.entries.forEach {
                    FilterChip(selected = it == orden, onClick = { orden = it }, label = { Text(it.texto) })
                }
            }
        }
        ordenar(lista, orden).forEach { opinion ->
            OpinionLibro(
                valoracion = opinion,
                esMia = opinion.usuarioName == sesion,
                onEditar = { porEditar = opinion },
                onEliminar = { porEliminar = opinion }
            )
        }
    }

    porEditar?.let { opinion ->
        EditarOpinion(opinion, cargando, onCerrar = { porEditar = null }) { nota, comentario ->
            opinion._id?.let { librosViewModel.editValoracion(it, nota, comentario) { porEditar = null } }
        }
    }
    porEliminar?.let { opinion ->
        EliminarOpinion(onCerrar = { porEliminar = null }) {
            opinion._id?.let { librosViewModel.deleteMiValoracion(it) }
            porEliminar = null
        }
    }
}

@Composable
private fun AvisoOpinar(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun OpinionLibro(valoracion: Valoracion, esMia: Boolean, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (esMia) "Tu opinión" else valoracion.usuarioName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = fechaOpinion(valoracion),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Estrellas(valoracion.valoracion)
        Text(valoracion.comentario, style = MaterialTheme.typography.bodyLarge)
        if (esMia) {
            Row {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
