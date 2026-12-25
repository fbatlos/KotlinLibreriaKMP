package org.example.projects.Screens

import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.theme.formatValoracion
import org.example.projects.theme.formatPrecio
import AppColors
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.actapp.componentes_login.ErrorDialog
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.TipoStock
import org.example.projects.BaseDeDatos.model.Valoracion
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.HeaderConHamburguesa
import org.example.projects.Screens.CommonParts.LayoutPrincipal
import org.example.projects.Screens.CommonParts.MenuBurger
import org.example.projects.Utils.Utils
import androidx.compose.material3.MaterialTheme as M3
import androidx.compose.material3.Text as Text3
import org.example.projects.Screens.LibrosMostrar.BotonFavorito
import org.example.projects.Screens.LibrosMostrar.EstadoStock
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.Screens.LibrosMostrar.abrirLibro
import org.example.projects.Screens.LibrosMostrar.cambiarFavorito
import org.example.projects.theme.Espacio
import org.example.projects.ViewModel.*
import java.time.LocalDateTime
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
            RatingComentario(
                libroSelected = libro,
                isLoading = isLoading,
                librosViewModel = librosViewModel,
                authViewModel = authViewModel,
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
    val gris = M3.colorScheme.onSurfaceVariant
    Column(modifier.widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
        Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
            Text3(libro.titulo?.replace("+", " ") ?: "Sin título", style = M3.typography.headlineLarge)
            Text3(libro.autores.joinToString(", ").replace("+", " "), style = M3.typography.titleMedium, color = gris)
            Text3(libro.categorias.joinToString(" · "), style = M3.typography.bodyMedium, color = gris)
        }
        Text3(
            text = formatValoracion(libro.valoracionMedia) ?: "Sin opiniones todavía",
            style = M3.typography.titleMedium,
            color = if (formatValoracion(libro.valoracionMedia) == null) gris else M3.colorScheme.tertiary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.m)
        ) {
            Text3(formatPrecio(libro.precio, libro.moneda), style = M3.typography.headlineMedium)
            EstadoStock(libro)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.s)
        ) {
            BotonPrincipal(
                texto = "Añadir a la cesta",
                onClick = onCesta,
                modifier = Modifier.weight(1f, fill = false).widthIn(max = 320.dp).fillMaxWidth(),
                enabled = libro.stock.tipo != TipoStock.AGOTADO
            )
            if (onFavorito != null) BotonFavorito(esFavorito, onFavorito)
        }
        Text3(
            text = libro.descripcion?.replace("+", " ") ?: "No hay descripción disponible",
            style = M3.typography.bodyLarge,
            modifier = Modifier.padding(top = Espacio.s)
        )
    }
}
//Valoración  del libro
@Composable
fun RatingComentario(
    libroSelected:Libro?,
    isLoading:Boolean,
    librosViewModel:LibrosViewModel,
    authViewModel: AuthViewModel,
    sharedViewModel: SharedViewModel
) {
    var enableComentar by remember { mutableStateOf(false) }
    var rating by remember { mutableStateOf(0) }
    var comentario by remember { mutableStateOf("") }

    val valoraciones by librosViewModel.valoraciones.collectAsState()
    val userName by authViewModel.username.collectAsState()

    Column(modifier = Modifier.padding(horizontal = Espacio.l).widthIn(max = 720.dp)) {
        Text3("Opiniones", style = M3.typography.titleLarge, modifier = Modifier.padding(bottom = Espacio.s))
        if (sharedViewModel.token.value != null && valoraciones?.none { it.usuarioName == userName } ?: true) {
            Row {
                for (i in 1..5) {
                    IconButton(onClick = { rating = i }) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = "Estrella $i",
                            tint = if (i <= rating) AppColors.warning else AppColors.grey,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = comentario,
                onValueChange = { comentario = it },
                label = { Text("Comentario", color = AppColors.primary) },
                placeholder = { Text("Escribe tu opinión...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = TextFieldDefaults.textFieldColors(
                    backgroundColor = AppColors.white,
                    focusedIndicatorColor = AppColors.primary,
                    unfocusedIndicatorColor = AppColors.greyBlue,
                    cursorColor = AppColors.primary,
                    textColor = AppColors.black,
                    placeholderColor = AppColors.grey,
                    disabledLabelColor = AppColors.primary,
                    disabledPlaceholderColor = AppColors.primary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (rating != 0 && comentario.length >= 4) {
                enableComentar = true
            } else {
                enableComentar = false
            }

            Button(
                onClick = {
                    librosViewModel.addValoracion(
                        Valoracion(
                            null,
                            libroSelected?._id!!,
                            userName,
                            rating,
                            comentario,
                            LocalDateTime.now().toString()
                        )
                    )

                    librosViewModel.fetchLibros()

                    enableComentar = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = AppColors.primary,
                    contentColor = AppColors.white
                ),
                enabled = enableComentar
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Enviar", style = MaterialTheme.typography.button.copy(fontSize = 16.sp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        when{
            valoraciones == null -> {
                Text("No se encontraron las valoraciones", color = AppColors.error)
            }

            valoraciones!!.isEmpty() -> {
                Text("Todavía no hay opiniones de este libro", color = AppColors.grey)
            }

            else -> {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(1),
                    modifier = Modifier
                        .height(250.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(valoraciones!!.sortedByDescending { it.fecha }) { valoracion ->
                        ValoracionesForm(
                            valoracion = valoracion
                        )
                    }
                }
            }
        }
    }
}
//Forma de la valoración
@Composable
fun ValoracionesForm(
    valoracion: Valoracion
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = AppColors.white,
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Nombre del usuario y fecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = valoracion.usuarioName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = AppColors.black
                )
                Text(
                    text = Utils.formatearFecha(valoracion.fecha),
                    fontSize = 12.sp,
                    color = AppColors.grey
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Valoración con estrellas
            Row {
                for (i in 1..5) {
                    Icon(
                        imageVector = if (i <= valoracion.valoracion) Icons.Default.Star else Icons.Outlined.Star,
                        contentDescription = "Estrella $i",
                        tint = if (i <= valoracion.valoracion) AppColors.warning else AppColors.grey,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Comentario
            Text(
                text = valoracion.comentario,
                fontSize = 14.sp,
                color = AppColors.darkGrey,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
